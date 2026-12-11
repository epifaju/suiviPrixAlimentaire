# Smoke — bootstrap Flyway (`flyway-init`)

Preuve non destructive que le contrat Compose fresh-green est sain.
Ne modifie **pas** V1–V17. Ne fait **pas** `docker compose down -v`.

Réf. : [`docs/FLYWAY.md`](../docs/FLYWAY.md).

## Prérequis

- Stack déjà démarrée (`docker compose up -d --build` une fois), ports : `5434`, `8082`, `15174`.
- `docker` / `docker compose` disponibles.

## 1. Contrat Compose

```bash
docker compose config --services
# attendu : postgres, flyway-init, backend, frontend, adminer

docker compose config | findstr /C:"flyway-init" /C:"service_completed_successfully"
# attendu : backend depends_on flyway-init → service_completed_successfully
```

## 2. One-shot `flyway-init`

```bash
docker inspect fpt-flyway-init --format "Status={{.State.Status}} ExitCode={{.State.ExitCode}}"
# attendu : Status=exited ExitCode=0

docker compose logs flyway-init --tail 40
# attendu (fresh) : « bootstrap terminé avec succès »
# ou (re-run)     : « déjà à jour (V1–V17) — no-op idempotent »
```

Sur un volume **vide**, les logs doivent aussi montrer l’échec attendu V16 → hotfix → repair → migrate V17 → gate OK.

## 3. Gate A — historique V1–V17

Même assert que le step CI **Evidence Gate A + Gate B** (`flyway-gate`).

```bash
docker exec fpt-postgres psql -U foodprice -d foodprice -At -c "
WITH expected AS (
  SELECT generate_series(1, 17)::text AS version
),
applied AS (
  SELECT version, bool_or(success) AS ok
  FROM flyway_schema_history
  WHERE version ~ '^[0-9]+$'
    AND version::int BETWEEN 1 AND 17
  GROUP BY version
)
SELECT
  COUNT(*) FILTER (WHERE a.ok IS TRUE)::text || '|' ||
  COUNT(*) FILTER (WHERE a.ok IS DISTINCT FROM TRUE)::text
FROM expected e
LEFT JOIN applied a ON a.version = e.version;
"
# attendu (strict) : 17|0
```

Détail :

```bash
docker exec fpt-postgres psql -U foodprice -d foodprice -c "
SELECT installed_rank, version, success, script
FROM flyway_schema_history
WHERE version ~ '^[0-9]+$'
ORDER BY installed_rank;
"
# attendu : 17 lignes, success = t pour V1…V17
```

## 4. Gate B — objets schéma V17

```bash
docker exec fpt-postgres psql -U foodprice -d foodprice -At -c "
SELECT CASE WHEN
  EXISTS (SELECT 1 FROM information_schema.columns
          WHERE table_name = 'price_entries' AND column_name = 'source')
  AND EXISTS (SELECT 1 FROM information_schema.tables
              WHERE table_name = 'stock_shortage_reports')
  AND EXISTS (SELECT 1 FROM information_schema.tables
              WHERE table_name = 'partner_api_clients')
THEN 'yes' ELSE 'no' END;
"
# attendu (strict, aligné CI) : yes
```

## 5. Santé HTTP (stack E2E)

```bash
curl -s http://localhost:8082/actuator/health
# attendu : "status":"UP" (et db UP)

curl -s "http://localhost:8082/api/v1/products?page=0&size=5"
# attendu : {"success":true,"data":{"content":[...

curl -s -o NUL -w "%{http_code}" http://localhost:15174/
# attendu : 200
```

PowerShell :

```powershell
(Invoke-RestMethod http://localhost:8082/actuator/health).status   # UP
(Invoke-RestMethod "http://localhost:8082/api/v1/products?page=0&size=5").success  # True
(Invoke-WebRequest http://localhost:15174/ -UseBasicParsing).StatusCode  # 200
```

## 6. Idempotence (optionnel, non destructif)

Sans `down -v` :

```bash
docker compose up flyway-init
docker compose logs flyway-init --tail 10
# attendu : no-op « déjà à jour » + ExitCode=0
```

## IntégrationTest / CI

| Preuve | Où |
|--------|-----|
| From-scratch V1–V17 | Job CI **`flyway-gate`** + smoke local **`FlywayBootstrapIT`** (Docker + bash + psql) |
| Unitaires Java | Job CI **`backend`** (`./mvnw test`) — `FlywayBootstrapIT` skip sans `psql` |
| E2E app Spring | `IntegrationTest` encore `@Disabled` (profil `migration-test` vide) |

Ne pas copier V1–V17 sous `migration-test`.

## Critères PASS

| Check | Critère |
|-------|---------|
| Service `flyway-init` | présent + `restart: "no"` + backend `service_completed_successfully` |
| Exit code | `0` |
| Gate A | `17\|0` (même SQL que CI `flyway-gate`) |
| Gate B | `yes` (même SQL que CI `flyway-gate`) |
| Health | `UP` |
| Catalogue public | HTTP 200 + `success: true` |
