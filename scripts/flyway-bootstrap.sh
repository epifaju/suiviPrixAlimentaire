#!/usr/bin/env bash
# ============================================================
# Fichier : scripts/flyway-bootstrap.sh
# Rôle    : Bootstrap Flyway from-scratch (V1–V17) avec contournement V16
# Voir    : docs/FLYWAY.md (contrat bootstrap)
# Usage   : service Compose flyway-init, CI, ou ops manuel
# ============================================================
# Env (toutes optionnelles sauf URL/user/password selon mode) :
#   DB_HOST          défaut postgres
#   DB_PORT          défaut 5432
#   DB_NAME          défaut foodprice
#   DB_USER          défaut foodprice
#   DB_PASS / PGPASSWORD
#   FLYWAY_URL       jdbc:postgresql://host:port/db (sinon dérivé)
#   FLYWAY_USER / FLYWAY_PASSWORD
#   FLYWAY_LOCATIONS filesystem:/flyway/sql  (Compose) ou classpath:db/migration
#   HOTFIX_SQL       chemin vers flyway-v16-hotfix.sql
#   WAIT_SECONDS     timeout wait Postgres (défaut 120)
#   SKIP_MIGRATE_ATTEMPT=1  → hotfix direct si V15 OK et V16 absente/failed
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
HOTFIX_SQL="${HOTFIX_SQL:-${SCRIPT_DIR}/flyway-v16-hotfix.sql}"
DB_HOST="${DB_HOST:-postgres}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-foodprice}"
DB_USER="${DB_USER:-${FLYWAY_USER:-foodprice}}"
DB_PASS="${DB_PASS:-${FLYWAY_PASSWORD:-${PGPASSWORD:-foodprice_dev}}}"
export PGPASSWORD="${DB_PASS}"
FLYWAY_URL="${FLYWAY_URL:-jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}}"
FLYWAY_USER="${FLYWAY_USER:-${DB_USER}}"
FLYWAY_PASSWORD="${FLYWAY_PASSWORD:-${DB_PASS}}"
FLYWAY_LOCATIONS="${FLYWAY_LOCATIONS:-filesystem:/flyway/sql}"
WAIT_SECONDS="${WAIT_SECONDS:-120}"
EXPECTED_MAX_VERSION="${EXPECTED_MAX_VERSION:-17}"

log()  { printf '[flyway-bootstrap] %s\n' "$*"; }
die()  { printf '[flyway-bootstrap] ERROR: %s\n' "$*" >&2; exit 1; }

require_cmd() {
  command -v "$1" >/dev/null 2>&1 || die "commande requise absente: $1"
}

psql_q() {
  psql -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" \
    -v ON_ERROR_STOP=1 -At "$@"
}

wait_postgres() {
  log "attente Postgres ${DB_HOST}:${DB_PORT}/${DB_NAME} (max ${WAIT_SECONDS}s)"
  local elapsed=0
  until psql_q -c "SELECT 1" >/dev/null 2>&1; do
    elapsed=$((elapsed + 2))
    if [ "${elapsed}" -ge "${WAIT_SECONDS}" ]; then
      die "Postgres non prêt après ${WAIT_SECONDS}s"
    fi
    sleep 2
  done
  log "Postgres prêt"
}

# Retourne 0 si V1..EXPECTED_MAX_VERSION sont toutes success=true (aucune absente / failed)
gate_v1_v17_ok() {
  local row
  row="$(psql_q -c "
    WITH expected AS (
      SELECT generate_series(1, ${EXPECTED_MAX_VERSION})::text AS version
    ),
    applied AS (
      SELECT version, bool_or(success) AS ok
      FROM flyway_schema_history
      WHERE version ~ '^[0-9]+\$'
        AND version::int BETWEEN 1 AND ${EXPECTED_MAX_VERSION}
      GROUP BY version
    )
    SELECT
      COUNT(*) FILTER (WHERE a.ok IS TRUE) AS ok_count,
      COUNT(*) FILTER (WHERE a.ok IS DISTINCT FROM TRUE) AS missing_or_failed
    FROM expected e
    LEFT JOIN applied a ON a.version = e.version;
  " 2>/dev/null || echo "0|17")"
  local ok_count missing
  ok_count="$(echo "${row}" | cut -d'|' -f1)"
  missing="$(echo "${row}" | cut -d'|' -f2)"
  [ "${ok_count}" = "${EXPECTED_MAX_VERSION}" ] && [ "${missing}" = "0" ]
}

# V16 failed OU (V15 OK et V16 pas encore success)
needs_v16_hotfix() {
  local flag
  flag="$(psql_q -c "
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
  ")"
  [ "${flag}" = "yes" ]
}

flyway_cmd() {
  if command -v flyway >/dev/null 2>&1; then
    flyway -url="${FLYWAY_URL}" -user="${FLYWAY_USER}" -password="${FLYWAY_PASSWORD}" \
      -locations="${FLYWAY_LOCATIONS}" "$@"
  elif [ -x "${SCRIPT_DIR}/../backend/mvnw" ] || [ -x "${SCRIPT_DIR}/../backend/mvnw.cmd" ]; then
    # Fallback hôte : Maven plugin (locations classpath)
    (
      cd "${SCRIPT_DIR}/../backend"
      ./mvnw -B \
        "-Dflyway.url=${FLYWAY_URL}" \
        "-Dflyway.user=${FLYWAY_USER}" \
        "-Dflyway.password=${FLYWAY_PASSWORD}" \
        "flyway:$1"
    )
  else
    die "ni flyway CLI ni backend/mvnw disponibles"
  fi
}

run_migrate() {
  log "flyway migrate"
  flyway_cmd migrate
}

run_repair() {
  log "flyway repair"
  flyway_cmd repair
}

apply_hotfix() {
  [ -f "${HOTFIX_SQL}" ] || die "hotfix introuvable: ${HOTFIX_SQL}"
  log "application hotfix ${HOTFIX_SQL}"
  psql -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" \
    -v ON_ERROR_STOP=1 -f "${HOTFIX_SQL}"
}

assert_gate() {
  log "gate: vérification V1–V${EXPECTED_MAX_VERSION} success=true"
  if ! gate_v1_v17_ok; then
    psql_q -c "
      SELECT installed_rank, version, success, script
      FROM flyway_schema_history
      WHERE version ~ '^[0-9]+\$'
      ORDER BY installed_rank;
    " >&2 || true
    die "gate échouée — V1–V${EXPECTED_MAX_VERSION} incomplètes ou failed"
  fi
  # Signaux schéma V17 (défense en profondeur)
  local v17_ok
  v17_ok="$(psql_q -c "
    SELECT CASE WHEN
      EXISTS (SELECT 1 FROM information_schema.columns
              WHERE table_name = 'price_entries' AND column_name = 'source')
      AND EXISTS (SELECT 1 FROM information_schema.tables
                  WHERE table_name = 'stock_shortage_reports')
      AND EXISTS (SELECT 1 FROM information_schema.tables
                  WHERE table_name = 'partner_api_clients')
    THEN 'yes' ELSE 'no' END;
  ")"
  [ "${v17_ok}" = "yes" ] || die "gate schéma V17 échouée (source / shortages / partners)"
  log "gate OK — V1–V${EXPECTED_MAX_VERSION} success=true + objets V17 présents"
}

# ---------- main ----------
require_cmd psql

wait_postgres

if gate_v1_v17_ok; then
  log "déjà à jour (V1–V${EXPECTED_MAX_VERSION}) — no-op idempotent"
  exit 0
fi

if [ "${SKIP_MIGRATE_ATTEMPT:-0}" != "1" ]; then
  log "tentative migrate initiale (échec V16 attendu sur from-scratch)"
  set +e
  run_migrate
  migrate_rc=$?
  set -e
  if [ "${migrate_rc}" -eq 0 ]; then
    if gate_v1_v17_ok; then
      log "migrate direct OK (pas de hotfix nécessaire)"
      exit 0
    fi
    log "migrate exit 0 mais gate incomplete — poursuite"
  else
    log "migrate a échoué (rc=${migrate_rc}) — analyse V16"
  fi
fi

if needs_v16_hotfix; then
  apply_hotfix
  run_repair
else
  log "hotfix V16 non requis (état historique inattendu) — repair + migrate"
  run_repair || true
fi

run_migrate
assert_gate
log "bootstrap terminé avec succès"
exit 0
