# Phase 2 — Communauté, ruptures, partenaires, prévisions

Fonctionnalités PRD §4.2 (**hors SMS/USSD** — voir [OUT_OF_SCOPE.md](./OUT_OF_SCOPE.md)).

## Migration V17

- `price_entries.source` : `COLLECTOR` | `COMMUNITY`
- Table `stock_shortage_reports`
- Table `partner_api_clients` (**non branchée** — auth partenaire **env-only** uniquement ; rappel [OUT_OF_SCOPE.md](./OUT_OF_SCOPE.md#api-partenaire--rappel-env-only-table-non-branchée))

## API

| Méthode | Route | Auth | Description |
|---------|-------|------|-------------|
| POST | `/api/v1/auth/signup` | Public | Self-register USER (rôle forcé, rate limit 10/min) |
| POST | `/api/v1/auth/register` | ADMIN | Création utilisateur (rôle au choix) |
| POST | `/api/v1/community/prices` | JWT USER+ | Contribution communautaire (5/jour) |
| GET | `/api/v1/stock-shortages` | Public | Liste ruptures **paginée** (`PageResponse`, size max 50) |
| POST | `/api/v1/stock-shortages` | JWT USER+ | Signaler une rupture |
| PATCH | `/api/v1/stock-shortages/{id}/confirm` | VALIDATOR+ | Confirmer (status `CONFIRMED`, audit `STOCK_SHORTAGE_CONFIRMED`) |
| PATCH | `/api/v1/stock-shortages/{id}/dismiss` | VALIDATOR+ | Clôturer (status `DISMISSED`, audit `STOCK_SHORTAGE_DISMISSED`) |
| GET | `/api/v1/prices/forecast` | Public | Prévision linéaire 14j |
| GET | `/api/v1/insights/public` | Public | Observatoire agrégé |
| GET | `/api/v1/insights/volatility` | Public | Top volatilité (30 j) |
| GET | `/api/v1/insights/heatmap?cityId=` | Public | Carte produit × marché (7 j) |
| GET | `/api/v1/partner/prices/today` | `X-API-Key` | Export partenaire |
| GET | `/api/v1/partner/stock-shortages` | `X-API-Key` | Ruptures pour partenaires |
| GET | `/api/v1/admin/assignments` | ADMIN | Liste paginée assignations |
| POST | `/api/v1/admin/assignments` | ADMIN | Créer assignation |
| PUT | `/api/v1/admin/assignments/{id}` | ADMIN | Modifier / soft-delete (`active=false`) |

## Self-register (contrat frontend)

```http
POST /api/v1/auth/signup
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "min8chars",
  "fullName": "Nom Complet",
  "phone": "+245..."   // optionnel
}
→ 201 ApiResponse<UserSummaryDto>  # role=USER toujours
```

Erreurs :
- `409` code `EMAIL_ALREADY_EXISTS`
- `429` code `RATE_LIMIT_EXCEEDED` (10 req/min)

Audit : `SELF_REGISTER`.

## Stock shortages list (contrat frontend)

```http
GET /api/v1/stock-shortages?page=0&size=20&marketId=&cityId=&status=REPORTED
→ 200 ApiResponse<PageResponse<StockShortageResponse>>
```

- `page` défaut `0`, `size` défaut `20`, **max 50**
- `status` défaut `REPORTED` si omis
- Shape page : `{ content, page, size, total, totalPages }`

## Forecast

Si historique insuffisant (< 4 points journaliers) :

```http
GET /api/v1/prices/forecast?productId=&marketId=
→ 422 code FORECAST_INSUFFICIENT_HISTORY
```

## Confirm / dismiss (contrat frontend)

```http
PATCH /api/v1/stock-shortages/{id}/confirm
Authorization: Bearer <jwt>
→ 200 ApiResponse<StockShortageResponse>  # status=CONFIRMED

PATCH /api/v1/stock-shortages/{id}/dismiss
Authorization: Bearer <jwt>
→ 200 ApiResponse<StockShortageResponse>  # status=DISMISSED
```

Erreurs métier : `422` code `STOCK_SHORTAGE_ALREADY_REVIEWED` si déjà confirmé/clôturé.

## Admin assignations

```http
GET  /api/v1/admin/assignments?page=0&size=20&collectorId=&marketId=&active=
POST /api/v1/admin/assignments
{ "collectorId", "marketId", "startDate", "endDate?" }
PUT  /api/v1/admin/assignments/{id}
{ "marketId?", "startDate?", "endDate?", "active?" }  # active=false → soft-delete
```

Audits : `ASSIGNMENT_CREATE`, `ASSIGNMENT_UPDATE`, `ASSIGNMENT_DELETE` (quand `active` passe à `false`).

`GET /api/v1/collector/assignments` inchangé.

## Clé API partenaire (env-only)

Aucune clé n’est commitée. Liste vide par défaut. **Auth DB non branchée** (table `partner_api_clients` schéma-only).

```bash
# Une clé (recommandé en pilote)
export PARTNER_API_KEY=your-secret-key

# Ou plusieurs via Spring Boot list binding
export APP_PARTNER_API_KEYS_0=key-one
export APP_PARTNER_API_KEYS_1=key-two
```

En-tête : `X-API-Key: <secret>`

- Comparaison **temps-constant** (`MessageDigest.isEqual`)
- Profil **prod** : démarrage refusé si aucune clé configurée
- Table `partner_api_clients` : schéma présent, **pas d’auth DB** — ne pas brancher sans feature dédiée ([OUT_OF_SCOPE.md](./OUT_OF_SCOPE.md#api-partenaire--rappel-env-only-table-non-branchée))

## Frontend

| Route | Page |
|-------|------|
| `/contribuer` | Contribution prix (connecté) |
| `/observatoire` | Dashboard institutionnel public |
| `/marche/:id` | Signalement rupture |
| `/historique/:productId/:marketId` | Carte prévision |

## Démarrage

```bash
docker compose up -d --build   # applique V17
export PARTNER_API_KEY=...     # requis pour /partner et pour prod
```

Tests E2E Phase 2 : `frontend/e2e/phase2.spec.ts`
