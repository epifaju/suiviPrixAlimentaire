# Flyway — incident V16 (from-scratch) et procédures

## Cause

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
| `docker compose` fresh (volume vide) | Backend ne démarre pas (Flyway fail au boot) |
| V17 (Phase 2 : `source`, shortages, partners) | **Jamais appliquée** tant que V16 n’est pas soldée |
| Seeds tendance V16 (Riz/Lait Bandim J-7…J-28) | Absents ; le point du jour Riz peut déjà exister via V11 |
| Forecast (≥ 4 points) | Peut manquer d’historique sur Bandim jusqu’à hotfix / saisie réelle |
| Tests Testcontainers (`IntegrationTest`) | Échoueraient s’ils rejouaient `classpath:db/migration` |
| CI (`./mvnw test`) | Unitaires OK ; `IntegrationTest` désactivé (voir ci-dessous) |

## Règles

- Ne **jamais** modifier `V1`…`V17`.
- Ne **pas** créer de V18 « pour réparer » V16 failed.
- Ops : script manuel [`scripts/flyway-v16-hotfix.sql`](../scripts/flyway-v16-hotfix.sql) puis `flyway repair` / `migrate`.
- Tests : **ne pas** copier V1–V17 sous `src/test/resources/db/migration-test/` (dette de double maintenance). Profil `integration` pointe vers ce dossier volontairement minimal ; forecast couvert par tests unitaires + fixture `@Sql` optionnelle.

---

## Procédure — Docker Compose fresh (dev local)

Prérequis : Docker, ports libres (`5434`, `8082`, `15174`, `8081`).

### 1. Reset volume + Postgres seul

```bash
cd C:\Users\epifa\cursor-workspace\suiviPrixAlimentaire

docker compose down -v
docker compose up -d postgres
```

Attendre le healthcheck :

```bash
docker compose ps
docker exec fpt-postgres pg_isready -U foodprice -d foodprice
```

### 2. Laisser Flyway échouer une fois sur V16 (option A — via backend)

```bash
docker compose up -d --build backend
docker compose logs backend --tail 80
```

Vous devez voir l’échec `23505` / V16. Le conteneur backend peut rester unhealthy / restart.

**Option B** — migrate Maven depuis l’hôte (Postgres exposé sur `5434`) :

```bash
cd backend
.\mvnw -B flyway:migrate
```

Même échec attendu sur V16.

### 3. Appliquer le hotfix SQL

Depuis la racine du monorepo (PowerShell) :

```powershell
Get-Content .\scripts\flyway-v16-hotfix.sql -Raw |
  docker exec -i fpt-postgres psql -U foodprice -d foodprice
```

Bash :

```bash
docker exec -i fpt-postgres psql -U foodprice -d foodprice < scripts/flyway-v16-hotfix.sql
```

Le script :

1. rejoue le DML V16 utile avec `ON CONFLICT DO NOTHING` (et gardes idempotentes) ;
2. retire une éventuelle ligne V16 failed ;
3. enregistre V16 comme **appliquée** (`success = true`) si absente.

### 4. Realigner checksums + appliquer V17

```bash
cd backend
.\mvnw -B flyway:repair
.\mvnw -B flyway:migrate
```

Vérifier :

```bash
docker exec fpt-postgres psql -U foodprice -d foodprice -c "SELECT installed_rank, version, success FROM flyway_schema_history ORDER BY installed_rank;"
```

Attendu : **V1–V17** avec `success = t` (dont V16).

### 5. Démarrer le reste de la stack

```bash
cd ..
docker compose up -d --build
docker compose ps
curl -s http://localhost:8082/actuator/health
```

Adminer : http://localhost:8081 — serveur `postgres`, DB/user `foodprice`.

### Contournement one-shot (Postgres seul, sans crash-loop backend)

Si vous préférez ne pas démarrer le backend avant le hotfix : migrate Maven jusqu’à l’échec V16 → hotfix → `repair` → `migrate` → seulement ensuite `docker compose up -d --build`.

---

## Procédure — repair dev local (DB déjà failed)

État typique : V1–V15 OK, V16 `success = false` (ou absente après rollback partiel), backend down.

```powershell
# 1) Hotfix
Get-Content .\scripts\flyway-v16-hotfix.sql -Raw |
  docker exec -i fpt-postgres psql -U foodprice -d foodprice

# 2) Checksums + suite
cd backend
.\mvnw -B flyway:repair
.\mvnw -B flyway:migrate

# 3) Redémarrer l’API
cd ..
docker compose up -d backend
```

Sans Docker pour Postgres (instance locale) :

```bash
psql "jdbc:postgresql://localhost:5434/foodprice" -U foodprice -f scripts/flyway-v16-hotfix.sql
# ou : psql -h localhost -p 5434 -U foodprice -d foodprice -f scripts/flyway-v16-hotfix.sql
cd backend && ./mvnw -B flyway:repair flyway:migrate
```

Credentials Maven Flyway : `backend/pom.xml` (`flyway.url` → `localhost:5434`).

---

## Procédure — CI

Workflow actuel : [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) exécute `./mvnw -B test` **sans** Postgres de service ni Testcontainers obligatoire pour le job.

| Test | Stratégie |
|------|-----------|
| `PriceForecastServiceTest` | Unitaire (Mockito), ≥ 4 points simulés — **pas de Flyway** |
| Fixture SQL forecast | `backend/src/test/resources/sql/forecast-history-seed.sql` pour un futur IT `@Sql` |
| `IntegrationTest` | Profil `integration` + `classpath:db/migration-test` (**sans** copie V1–V17) + **`@Disabled`** tant que V16 prod est cassée from-scratch |

**Ne pas** activer en CI un migrate from-scratch sur `classpath:db/migration` tant que V16 n’est pas contournée ops-side (hotfix) ou remplacée par une stratégie durable hors migrations immuables.

Si un job CI ajoute Postgres + `flyway:migrate` :

1. soit enchaîner hotfix + `repair` + `migrate` après l’échec V16 (fragile) ;
2. soit documenter le job comme **attendu rouge** sur V16 et le retirer du gate merge ;
3. soit tester uniquement `flyway:validate` sur une DB déjà migrée (ne détecte pas le conflit DML from-scratch).

---

## Profil test `integration` / `migration-test`

Fichiers :

- `backend/src/test/resources/application-integration.yml` → `spring.flyway.locations=classpath:db/migration-test`
- `backend/src/test/resources/db/migration-test/README.md` → **interdiction** de dupliquer V1–V17
- `IntegrationTest` → `@ActiveProfiles("integration")` + `@Disabled` (réf. ce document)

Quand une correction durable existera (process ops automatisé ou nouvelle stratégie hors rewrite V16), retirer `@Disabled` et brancher un jeu de migrations de test **volontairement** minimal (schéma de smoke), sans cloner tout le dossier prod.

---

## Forecast — seed `@Sql` (léger)

Fichier : `backend/src/test/resources/sql/forecast-history-seed.sql`

- ≥ 4 dates `APPROVED` distinctes pour Riz @ Mercado de Bandim (hors conflit jour courant si déjà seedé).
- Usage prévu : `@Sql(scripts = "/sql/forecast-history-seed.sql")` sur un IT forecast uniquement.
- Les tests unitaires forecast **n’en dépendent pas**.

---

## Checklist post-hotfix

- [ ] `flyway_schema_history` : V16 et V17 `success = true`
- [ ] Colonne `price_entries.source` existe (V17)
- [ ] Tables `stock_shortage_reports` / `partner_api_clients` existent
- [ ] `GET /actuator/health` → UP
- [ ] Optionnel : historique Bandim Riz/Lait sur plusieurs dates (`comment` pilote V16 ou fixture)

## Fichiers liés

| Fichier | Rôle |
|---------|------|
| `scripts/flyway-v16-hotfix.sql` | Contournement ops après fail V16 |
| `backend/src/main/resources/db/migration/V16__*.sql` | **Immuable** — ne pas éditer |
| `backend/src/test/resources/sql/forecast-history-seed.sql` | Seed forecast tests |
| `backend/src/test/resources/db/migration-test/` | Emplacement Flyway profil `integration` (pas de copie V1–V17) |
