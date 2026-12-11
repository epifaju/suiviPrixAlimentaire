# Flyway — incident V16 (from-scratch) et procédures

## Contrat bootstrap from-scratch (V1–V17)

**Objectif** : industrialiser un démarrage base vide jusqu’à **V17 success**, sans éditer `V1`…`V17`, sans V18 « réparation », sans placer le hotfix dans `classpath:db/migration`.

### Règles absolues

| Règle | Détail |
|-------|--------|
| Immutabilité | Ne jamais modifier `backend/.../db/migration/V1`…`V17` |
| Pas de V18 fix | Une V18 ne répare pas une V16 `success=false` |
| Hotfix hors classpath | Uniquement `scripts/flyway-v16-hotfix.sql` |
| Idempotence | Relancer bootstrap / hotfix = no-op si V1–V17 déjà OK |
| Outil | Service Compose `flyway-init` (ou scripts hôte) **avant** le backend Spring |

### Séquence obligatoire

```text
1. wait postgres          (healthcheck / pg_isready / SELECT 1)
2. gate précoce           si V1–V17 success → EXIT 0 (no-op)
3. migrate attempt        flyway migrate (échec V16 23505 attendu sur from-scratch)
4. detect V16             failed (success=false) OU absente après V15 OK
5. hotfix                 psql -f scripts/flyway-v16-hotfix.sql
6. repair                 flyway repair  (checksum V16 realigné)
7. migrate                flyway migrate → applique V17
8. assert gate            V1–V17 success=true + objets schéma V17
```

Implémentation de référence :

| Artefact | Rôle |
|----------|------|
| [`scripts/flyway-bootstrap.sh`](../scripts/flyway-bootstrap.sh) | Orchestrateur Linux / conteneur `flyway-init` |
| [`scripts/flyway-bootstrap.ps1`](../scripts/flyway-bootstrap.ps1) | Orchestrateur Windows (mvnw + psql / docker exec) |
| [`scripts/flyway-v16-hotfix.sql`](../scripts/flyway-v16-hotfix.sql) | DML V16 idempotent + soldate historique Flyway |
| [`scripts/Dockerfile.flyway-init`](../scripts/Dockerfile.flyway-init) | Image (Flyway CLI + `psql` + bootstrap) |
| [`docker-compose.yml`](../docker-compose.yml) / [`docker-compose.prod.yml`](../docker-compose.prod.yml) | `flyway-init` intégré (chemin principal) |
| [`docker-compose.flyway-init.yml`](../docker-compose.flyway-init.yml) | Overlay de référence (optionnel) |

```bash
# Chemin principal — fresh Compose (flyway-init automatique)
docker compose down -v && docker compose up -d --build

# Conteneur / CI (script seul)
./scripts/flyway-bootstrap.sh

# Windows (Postgres Compose sur :5434, sans rebuild stack)
.\scripts\flyway-bootstrap.ps1 -ViaDockerExec
```

### Critères de gate (succès)

**Gate A — historique Flyway** (bloquant) :

```sql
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
  COUNT(*) FILTER (WHERE a.ok IS TRUE) AS ok_count,          -- doit = 17
  COUNT(*) FILTER (WHERE a.ok IS DISTINCT FROM TRUE) AS bad  -- doit = 0
FROM expected e
LEFT JOIN applied a ON a.version = e.version;
```

Contrôle rapide :

```sql
SELECT version, success
FROM flyway_schema_history
WHERE version ~ '^[0-9]+$' AND version::int BETWEEN 1 AND 17
ORDER BY version::int;
-- 17 lignes, success = t pour chacune (dont V16 et V17)
```

**Gate B — schéma V17** (défense en profondeur) :

| Signal | Attendu |
|--------|---------|
| `price_entries.source` | colonne présente |
| `stock_shortage_reports` | table présente |
| `partner_api_clients` | table présente |

Les scripts bootstrap exécutent A + B ; exit ≠ 0 si l’un échoue.

### Notes devops (Compose)

```yaml
# Ordre de démarrage
postgres (healthy)
  → flyway-init (restart: "no", exit 0 = completed_successfully)
    → backend (depends_on flyway-init: service_completed_successfully)
      → frontend (depends_on backend: service_healthy)
```

| Point | Recommandation |
|-------|----------------|
| `postgres.healthcheck` | `pg_isready -U $DB_USER -d foodprice` (déjà en place) |
| `flyway-init` | build `scripts/Dockerfile.flyway-init` ; volume **RO** `db/migration` → `/flyway/sql` |
| Hotfix | **dans l’image** (`/scripts/…`), jamais sous `classpath:db/migration` |
| CRLF | `.gitattributes` force LF sur `*.sh` ; le Dockerfile fait aussi `sed` anti-`bash\r` |
| `backend` | `depends_on: flyway-init: condition: service_completed_successfully` |
| Spring Flyway | laisser `enabled: true` en sécurité (no-op si déjà à jour) **ou** désactiver migrate au boot une fois `flyway-init` fiable |
| Prod | même séquence dans `docker-compose.prod.yml` ; secrets via env (`DB_*` / `FLYWAY_*`) ; pas de crash-loop backend sur V16 |
| Fresh | `docker compose down -v && docker compose up -d --build` (dev) — **pas** de psql manuel |

Détection « besoin hotfix » (utilisée par les scripts) :

- ligne `version='16' AND success=false`, **ou**
- `V15` success **et** pas de `V16` success.

---

## Cause (incident V16)

Sur une base **vide** (migrate from-scratch), la chaîne **V1 → V17** s’arrête à **V16**.

| Élément | Détail |
|--------|--------|
| Contrainte (V5) | `UNIQUE (product_id, market_id, collector_id, price_date)` → `uq_price_entries_product_market_collector_date` |
| V11 | Insère déjà `Riz` @ `Mercado de Bandim` @ `CURRENT_DATE` pour `collector@foodprice.local` |
| V16 | Réinsère le même triplet avec `day_offset = 0` (`CURRENT_DATE`) dans l’historique pilote |
| Garde V16 | `NOT EXISTS (... comment = 'Donnée pilote tendance V16')` — **ne voit pas** la ligne V11 (autre `comment`) |
| Erreur | PostgreSQL `23505` → migration V16 **FAILED** (transaction annulée) |

**V1–V17 sont immuables.** Aucune V18 ne peut sauver une migration déjà failed : Flyway n’exécute pas la suite tant que l’échec n’est pas traité.

Preuve typique :

```text
SQL State  : 23505
constraint : uq_price_entries_product_market_collector_date
Key (product_id, market_id, collector_id, price_date)=(…, …, …, <aujourd'hui>) already exists.
Location   : V16__pilot_guinea_bissau_enrichment.sql
```

Après rollback SQL : schéma = état post-V15. Historique Flyway : V1–V15 (+ éventuelle ligne V16 `success = false`).

## Impact

| Surface | Effet |
|---------|--------|
| `docker compose` fresh (volume vide) | Sans `flyway-init` : backend crash-loop V16 ; **avec** `flyway-init` (intégré) : bootstrap auto puis backend healthy |
| V17 (Phase 2 : `source`, shortages, partners) | **Jamais appliquée** tant que V16 n’est pas soldée |
| Seeds tendance V16 (Riz/Lait Bandim J-7…J-28) | Absents ; le point du jour Riz peut déjà exister via V11 |
| Forecast (≥ 4 points) | Peut manquer d’historique sur Bandim jusqu’à hotfix / saisie réelle |
| Tests Testcontainers (`FlywayBootstrapIT`) | Smoke bootstrap (Docker + bash + psql) ; skip sinon — pas de copie V1–V17 |
| CI job `backend` | Unitaires Mockito ; `FlywayBootstrapIT` skip (pas de `psql` installé) |
| CI job `flyway-gate` | Preuve from-scratch obligatoire (Postgres service + bootstrap + gates A/B) |
| `IntegrationTest` (E2E app) | Différé (profil `migration-test` volontairement vide) |

## Règles

- Ne **jamais** modifier `V1`…`V17`.
- Ne **pas** créer de V18 « pour réparer » V16 failed.
- Ops : contrat bootstrap ci-dessus (`scripts/flyway-bootstrap.*` + hotfix) puis `repair` / `migrate`.
- Tests : **ne pas** copier V1–V17 sous `src/test/resources/db/migration-test/` (dette de double maintenance). Profil `integration` pointe vers ce dossier volontairement minimal ; forecast couvert par tests unitaires + fixture `@Sql` optionnelle.

---

## Procédure — Docker Compose fresh (dev local)

Prérequis : Docker, ports libres (`5434`, `8082`, `15174`, `8081`).

### Chemin principal (automatisé — recommandé)

`flyway-init` est intégré dans `docker-compose.yml` : aucun overlay, aucun `psql` manuel.

```bash
cd C:\Users\epifa\cursor-workspace\suiviPrixAlimentaire

docker compose down -v
docker compose up -d --build
```

Séquence : postgres (healthy) → `flyway-init` (wait → migrate → hotfix si besoin → repair → migrate → gate, exit 0) → backend → frontend.

Preuves :

```bash
docker compose ps
docker compose logs flyway-init --tail 40
# doit contenir : « bootstrap terminé avec succès » ou « déjà à jour … no-op »
curl -s http://localhost:8082/actuator/health
```

Adminer : http://localhost:8081 — serveur `postgres`, DB/user `foodprice`.

Prod (même idée) :

```bash
docker compose -f docker-compose.prod.yml --env-file .env.prod down -v
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
```

### Chemin manuel (secours / DB déjà failed hors Compose)

Utiliser uniquement si `flyway-init` n’est pas disponible (hôte sans rebuild, CI partielle, repair ponctuel).

#### Bootstrap one-shot hôte

```powershell
.\scripts\flyway-bootstrap.ps1 -ViaDockerExec
```

```bash
DB_HOST=localhost DB_PORT=5434 FLYWAY_URL=jdbc:postgresql://localhost:5434/foodprice \
  ./scripts/flyway-bootstrap.sh
```

#### Pas-à-pas legacy (déconseillé comme chemin principal)

Ne plus « laisser planter le backend puis hotfix » pour un fresh start : préférer `docker compose up -d --build`.

Si une base est déjà en V16 `success=false` :

```powershell
Get-Content .\scripts\flyway-v16-hotfix.sql -Raw |
  docker exec -i fpt-postgres psql -U foodprice -d foodprice
cd backend
.\mvnw -B flyway:repair
.\mvnw -B flyway:migrate
cd ..
docker compose up -d backend
```

---

## Procédure — repair dev local (DB déjà failed)

État typique : V1–V15 OK, V16 `success = false` (ou absente après rollback partiel), backend down.

```powershell
.\scripts\flyway-bootstrap.ps1 -ViaDockerExec -SkipMigrateAttempt
# ou pas-à-pas :
Get-Content .\scripts\flyway-v16-hotfix.sql -Raw |
  docker exec -i fpt-postgres psql -U foodprice -d foodprice
cd backend
.\mvnw -B flyway:repair
.\mvnw -B flyway:migrate
cd ..
docker compose up -d backend
```

Sans Docker pour Postgres (instance locale) :

```bash
psql -h localhost -p 5434 -U foodprice -d foodprice -f scripts/flyway-v16-hotfix.sql
cd backend && ./mvnw -B flyway:repair flyway:migrate
```

Credentials Maven Flyway : `backend/pom.xml` (`flyway.url` → `localhost:5434`).

---

## Procédure — CI

### Chemin actif — job `flyway-gate`

Workflow : [`.github/workflows/ci.yml`](../.github/workflows/ci.yml)

| Job | Rôle |
|-----|------|
| `backend` | `./mvnw -B test` (JDK 21) — unitaires, **sans** Postgres de service |
| `frontend` | `npm ci` / `npm test` / `npm run build` (Node 20) |
| **`flyway-gate`** | Contrat P5 : bootstrap **from-scratch** V1–V17 sur Postgres 16 |

Le job **`flyway-gate`** (parallèle aux unitaires) :

1. Service GitHub Actions `postgres:16` (`POSTGRES_DB/USER/PASSWORD` = `foodprice` / `foodprice` / `foodprice_dev` — aligné defaults scripts, **aucun secret** repo)
2. JDK 21 + `postgresql-client` + `chmod` / anti-CRLF sur `scripts/flyway-bootstrap.sh`
3. Exécute **`./scripts/flyway-bootstrap.sh`** (pas un `flyway:migrate` nu)  
   - Credentials : `DB_HOST=localhost`, `DB_PORT=5432`, `DB_NAME` / `DB_USER` / `DB_PASS` (defaults foodprice)  
   - Flyway via `backend/mvnw` → `classpath:db/migration` uniquement  
   - Hotfix : `scripts/flyway-v16-hotfix.sql` (**hors** `db/migration`)
4. Evidence SQL explicite : **Gate A** (17 versions `success=true`) + **Gate B** (`price_entries.source`, `stock_shortage_reports`, `partner_api_clients`)
5. `timeout-minutes: 15`

Échec du bootstrap ou des gates → job rouge (merge bloqué si branch protection exige ce check).

```bash
# Équivalent local (Linux / Git Bash) — Postgres déjà up sur :5432
DB_HOST=localhost DB_PORT=5432 \
  DB_NAME=foodprice DB_USER=foodprice DB_PASS=foodprice_dev \
  FLYWAY_URL=jdbc:postgresql://localhost:5432/foodprice \
  ./scripts/flyway-bootstrap.sh
```

### Complémentarité `backend` vs `flyway-gate`

| Job | Ce qu’il prouve | Ce qu’il ne fait pas |
|-----|-----------------|----------------------|
| **`backend`** | Logique métier (Mockito / MockMvc), compile, surefire | Pas de Postgres de service ; pas de bootstrap V1–V17 |
| **`flyway-gate`** | Contrat P5 from-scratch : bootstrap + Gate A + Gate B | Pas les tests unitaires Java |

Les jobs `backend` / `frontend` / `flyway-gate` tournent **en parallèle**. Le job **`e2e`** (Playwright) réutilise Compose + `flyway-init` (même bootstrap) ; un merge sain exige les gates verts (branch protection).

### Tests unitaires / IT (hors gate)

| Test | Stratégie |
|------|-----------|
| `PriceForecastServiceTest` | Unitaire (Mockito), ≥ 4 points simulés — **pas de Flyway** |
| Fixture SQL forecast | `backend/src/test/resources/sql/forecast-history-seed.sql` pour un futur IT `@Sql` |
| **`FlywayBootstrapIT`** | Testcontainers Postgres 16 → `scripts/flyway-bootstrap.sh` → assert Gate A + B en JDBC. **Skip** si Docker / bash / psql absents (cas typique du job `backend` sans `postgresql-client`). Windows : Git Bash détecté automatiquement (`BASH_PATH` override possible). Preuve locale optionnelle ; **preuve CI merge = `flyway-gate`**. |
| `IntegrationTest` | E2E app (login → saisie → validation → export) encore **`@Disabled`** : profil `integration` + `migration-test` sans V1–V17. Réactiver seulement avec un wiring bootstrap-then-Spring dédié, **sans** cloner les migrations prod. |

Ne pas activer un migrate from-scratch « brut » (`flyway:migrate` seul) dans le gate merge : toujours passer par `scripts/flyway-bootstrap.sh`.
---

## Profil test `integration` / `migration-test`

Fichiers :

- `backend/src/test/resources/application-integration.yml` → `spring.flyway.locations=classpath:db/migration-test`
- `backend/src/test/resources/db/migration-test/README.md` → **interdiction** de dupliquer V1–V17
- `FlywayBootstrapIT` → smoke schéma actif (hors Spring context ; script bootstrap)
- `IntegrationTest` → `@ActiveProfiles("integration")` + `@Disabled` (E2E app différé ; réf. ce document)

Le smoke schéma **n’utilise pas** `migration-test` : il exécute le même bootstrap que Compose / CI contre une base vide Testcontainers.

---

## Forecast — seed `@Sql` (léger)

Fichier : `backend/src/test/resources/sql/forecast-history-seed.sql`

- ≥ 4 dates `APPROVED` distinctes pour Riz @ Mercado de Bandim (hors conflit jour courant si déjà seedé).
- Usage prévu : `@Sql(scripts = "/sql/forecast-history-seed.sql")` sur un IT forecast uniquement.
- Les tests unitaires forecast **n’en dépendent pas**.

---

## Checklist post-bootstrap / post-hotfix

- [ ] Gate A : `flyway_schema_history` V1–V17 toutes `success = true`
- [ ] Gate B : colonne `price_entries.source` + tables `stock_shortage_reports` / `partner_api_clients`
- [ ] `GET /actuator/health` → UP
- [ ] Optionnel : historique Bandim Riz/Lait sur plusieurs dates (`comment` pilote V16 ou fixture)

## Fichiers liés

| Fichier | Rôle |
|---------|------|
| `scripts/flyway-bootstrap.sh` | Orchestrateur bootstrap (Compose / CI) |
| `scripts/flyway-bootstrap.ps1` | Idem Windows (mvnw) |
| `scripts/flyway-v16-hotfix.sql` | Contournement ops après fail V16 (hors classpath) |
| `scripts/Dockerfile.flyway-init` | Image one-shot Flyway+psql |
| `scripts/smoke-flyway-bootstrap.md` | Smoke non destructif (gates + health) — preuve ops |
| `docker-compose.yml` / `docker-compose.prod.yml` | `flyway-init` intégré + `depends_on` backend |
| `docker-compose.flyway-init.yml` | Overlay de référence (optionnel) |
| `.github/workflows/ci.yml` | Job **`flyway-gate`** (contrat P5) |
| `backend/src/main/resources/db/migration/V16__*.sql` | **Immuable** — ne pas éditer |
| `backend/src/test/resources/sql/forecast-history-seed.sql` | Seed forecast tests |
| `backend/src/test/resources/db/migration-test/` | Emplacement Flyway profil `integration` (pas de copie V1–V17) |
| `backend/src/test/java/com/foodprice/FlywayBootstrapIT.java` | Smoke schéma Testcontainers + bootstrap (skip sans Docker/bash/psql) |
