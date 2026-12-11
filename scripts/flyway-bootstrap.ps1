# ============================================================
# Fichier : scripts/flyway-bootstrap.ps1
# Rôle    : Bootstrap Flyway from-scratch (V1–V17) avec contournement V16
# Voir    : docs/FLYWAY.md (contrat bootstrap)
# Usage   : ops local Windows (Docker Compose Postgres + mvnw)
# ============================================================
# Exemples :
#   .\scripts\flyway-bootstrap.ps1
#   .\scripts\flyway-bootstrap.ps1 -ViaDockerExec
#   .\scripts\flyway-bootstrap.ps1 -DbHost localhost -DbPort 5434
# ============================================================
[CmdletBinding()]
param(
    [string]$DbHost = $(if ($env:DB_HOST) { $env:DB_HOST } else { "localhost" }),
    [int]$DbPort = $(if ($env:DB_PORT) { [int]$env:DB_PORT } else { 5434 }),
    [string]$DbName = $(if ($env:DB_NAME) { $env:DB_NAME } else { "foodprice" }),
    [string]$DbUser = $(if ($env:DB_USER) { $env:DB_USER } else { "foodprice" }),
    [string]$DbPass = $(if ($env:DB_PASS) { $env:DB_PASS } elseif ($env:PGPASSWORD) { $env:PGPASSWORD } else { "foodprice_dev" }),
    [string]$HotfixSql = "",
    [string]$PostgresContainer = $(if ($env:POSTGRES_CONTAINER) { $env:POSTGRES_CONTAINER } else { "fpt-postgres" }),
    [switch]$ViaDockerExec,
    [switch]$SkipMigrateAttempt,
    [int]$WaitSeconds = 120,
    [int]$ExpectedMaxVersion = 17
)

$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$RepoRoot = Split-Path -Parent $ScriptDir
if (-not $HotfixSql) {
    $HotfixSql = Join-Path $ScriptDir "flyway-v16-hotfix.sql"
}
$FlywayUrl = if ($env:FLYWAY_URL) { $env:FLYWAY_URL } else { "jdbc:postgresql://${DbHost}:${DbPort}/${DbName}" }
$env:PGPASSWORD = $DbPass

function Write-Log([string]$Message) {
    Write-Host "[flyway-bootstrap] $Message"
}

function Invoke-PsqlQuery {
    param([Parameter(Mandatory)][string]$Sql, [switch]$File)
    if ($ViaDockerExec) {
        if ($File) {
            Get-Content -Raw -Path $Sql | docker exec -i $PostgresContainer `
                psql -U $DbUser -d $DbName -v ON_ERROR_STOP=1
            if ($LASTEXITCODE -ne 0) { throw "psql hotfix failed (docker exec)" }
            return
        }
        $out = $Sql | docker exec -i $PostgresContainer `
            psql -U $DbUser -d $DbName -v ON_ERROR_STOP=1 -At
        if ($LASTEXITCODE -ne 0) { throw "psql query failed (docker exec)" }
        return ($out | Out-String).Trim()
    }

    if (-not (Get-Command psql -ErrorAction SilentlyContinue)) {
        throw "psql absent — installez le client PostgreSQL ou utilisez -ViaDockerExec"
    }
    if ($File) {
        & psql -h $DbHost -p $DbPort -U $DbUser -d $DbName -v ON_ERROR_STOP=1 -f $Sql
        if ($LASTEXITCODE -ne 0) { throw "psql hotfix failed" }
        return
    }
    $out = & psql -h $DbHost -p $DbPort -U $DbUser -d $DbName -v ON_ERROR_STOP=1 -At -c $Sql
    if ($LASTEXITCODE -ne 0) { throw "psql query failed" }
    return ($out | Out-String).Trim()
}

function Wait-Postgres {
    Write-Log "attente Postgres ${DbHost}:${DbPort}/${DbName} (max ${WaitSeconds}s)"
    $elapsed = 0
    while ($true) {
        try {
            $null = Invoke-PsqlQuery -Sql "SELECT 1"
            Write-Log "Postgres prêt"
            return
        } catch {
            $elapsed += 2
            if ($elapsed -ge $WaitSeconds) {
                throw "Postgres non prêt après ${WaitSeconds}s"
            }
            Start-Sleep -Seconds 2
        }
    }
}

function Test-GateV1V17 {
    $sql = @"
WITH expected AS (
  SELECT generate_series(1, $ExpectedMaxVersion)::text AS version
),
applied AS (
  SELECT version, bool_or(success) AS ok
  FROM flyway_schema_history
  WHERE version ~ '^[0-9]+$'
    AND version::int BETWEEN 1 AND $ExpectedMaxVersion
  GROUP BY version
)
SELECT
  COUNT(*) FILTER (WHERE a.ok IS TRUE)::text || '|' ||
  COUNT(*) FILTER (WHERE a.ok IS DISTINCT FROM TRUE)::text
FROM expected e
LEFT JOIN applied a ON a.version = e.version;
"@
    try {
        $row = Invoke-PsqlQuery -Sql $sql
    } catch {
        return $false
    }
    $parts = $row -split '\|'
    return ($parts[0] -eq "$ExpectedMaxVersion" -and $parts[1] -eq "0")
}

function Test-NeedsV16Hotfix {
    $sql = @"
SELECT CASE
  WHEN NOT EXISTS (
    SELECT 1 FROM information_schema.tables
    WHERE table_schema = 'public' AND table_name = 'flyway_schema_history'
  ) THEN 'no'
  WHEN EXISTS (
    SELECT 1 FROM flyway_schema_history WHERE version = '16' AND success = FALSE
  ) THEN 'yes'
  WHEN EXISTS (
    SELECT 1 FROM flyway_schema_history WHERE version = '15' AND success = TRUE
  ) AND NOT EXISTS (
    SELECT 1 FROM flyway_schema_history WHERE version = '16' AND success = TRUE
  ) THEN 'yes'
  ELSE 'no'
END;
"@
    return ((Invoke-PsqlQuery -Sql $sql) -eq "yes")
}

function Invoke-Flyway([string]$Goal) {
    $mvnw = Join-Path $RepoRoot "backend\mvnw.cmd"
    if (-not (Test-Path $mvnw)) { $mvnw = Join-Path $RepoRoot "backend\mvnw" }
    if (-not (Test-Path $mvnw)) { throw "backend/mvnw introuvable" }
    Write-Log "flyway $Goal"
    Push-Location (Join-Path $RepoRoot "backend")
    try {
        & $mvnw -B "-Dflyway.url=$FlywayUrl" "-Dflyway.user=$DbUser" "-Dflyway.password=$DbPass" "flyway:$Goal"
        return $LASTEXITCODE
    } finally {
        Pop-Location
    }
}

function Assert-Gate {
    Write-Log "gate: vérification V1–V$ExpectedMaxVersion success=true"
    if (-not (Test-GateV1V17)) {
        try {
            Invoke-PsqlQuery -Sql @"
SELECT installed_rank || '|' || version || '|' || success::text || '|' || COALESCE(script,'')
FROM flyway_schema_history
WHERE version ~ '^[0-9]+$'
ORDER BY installed_rank;
"@
        } catch { }
        throw "gate échouée — V1–V$ExpectedMaxVersion incomplètes ou failed"
    }
    $v17 = Invoke-PsqlQuery -Sql @"
SELECT CASE WHEN
  EXISTS (SELECT 1 FROM information_schema.columns
          WHERE table_name = 'price_entries' AND column_name = 'source')
  AND EXISTS (SELECT 1 FROM information_schema.tables
              WHERE table_name = 'stock_shortage_reports')
  AND EXISTS (SELECT 1 FROM information_schema.tables
              WHERE table_name = 'partner_api_clients')
THEN 'yes' ELSE 'no' END;
"@
    if ($v17 -ne "yes") {
        throw "gate schéma V17 échouée (source / shortages / partners)"
    }
    Write-Log "gate OK — V1–V$ExpectedMaxVersion success=true + objets V17 présents"
}

# ---------- main ----------
if (-not (Test-Path $HotfixSql)) {
    throw "hotfix introuvable: $HotfixSql"
}

# Docker Compose local : préférer -ViaDockerExec si le conteneur tourne
if (-not $ViaDockerExec) {
    $running = docker ps --format "{{.Names}}" 2>$null
    if ($running -match [regex]::Escape($PostgresContainer)) {
        Write-Log "conteneur $PostgresContainer détecté — bascule -ViaDockerExec"
        $ViaDockerExec = $true
    }
}

Wait-Postgres

if (Test-GateV1V17) {
    Write-Log "déjà à jour (V1–V$ExpectedMaxVersion) — no-op idempotent"
    exit 0
}

if (-not $SkipMigrateAttempt) {
    Write-Log "tentative migrate initiale (échec V16 attendu sur from-scratch)"
    $rc = 0
    try {
        $rc = Invoke-Flyway "migrate"
    } catch {
        $rc = 1
    }
    if ($rc -eq 0 -and (Test-GateV1V17)) {
        Write-Log "migrate direct OK (pas de hotfix nécessaire)"
        exit 0
    }
    Write-Log "migrate rc=$rc — analyse V16"
}

if (Test-NeedsV16Hotfix) {
    Write-Log "application hotfix $HotfixSql"
    Invoke-PsqlQuery -Sql $HotfixSql -File
    $null = Invoke-Flyway "repair"
    if ($LASTEXITCODE -ne 0) { throw "flyway repair failed" }
} else {
    Write-Log "hotfix V16 non requis — repair + migrate"
    $null = Invoke-Flyway "repair"
}

$rc = Invoke-Flyway "migrate"
if ($rc -ne 0) { throw "flyway migrate final failed (rc=$rc)" }

Assert-Gate
Write-Log "bootstrap terminé avec succès"
exit 0
