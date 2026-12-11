# migration-test (profil `integration`)

**Ne pas copier** les migrations prod `V1`…`V17` ici.

Cause : `V16__pilot_guinea_bissau_enrichment.sql` échoue from-scratch (UNIQUE Riz/Bandim/aujourd’hui vs V11). Dupliquer tout le dossier prod créerait une dette de double maintenance.

- Procédures ops / CI : [`docs/FLYWAY.md`](../../../../../../docs/FLYWAY.md)
- Hotfix manuel : [`scripts/flyway-v16-hotfix.sql`](../../../../../../scripts/flyway-v16-hotfix.sql)
- Smoke schéma : `FlywayBootstrapIT` (Testcontainers + `scripts/flyway-bootstrap.sh`) + job CI `flyway-gate`
- Forecast : fixture `@Sql` → `classpath:sql/forecast-history-seed.sql`

Ce dossier reste volontairement **sans** scripts `V*.sql`. L’E2E `IntegrationTest` (profil `integration`) est différé ; la preuve from-scratch ne passe **pas** par ce classpath.
