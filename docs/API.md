# Référence API — Food Price Tracker

Base URL : `/api/v1`  
Format : JSON `{ "success": true, "data": ..., "message": "..." }`  
Auth : `Authorization: Bearer <accessToken>` sauf endpoints publics.

## Authentification

| Méthode | Path | Rôle | Description |
|---------|------|------|-------------|
| POST | `/auth/login` | Public | Connexion |
| POST | `/auth/refresh` | Public | Renouveler les tokens |
| POST | `/auth/logout` | Auth | Déconnexion |
| GET | `/auth/me` | Auth | Profil courant |
| POST | `/auth/signup` | Public | Self-register (rôle forcé `USER`, rate limit 10/min) |
| POST | `/auth/register` | ADMIN | Créer un utilisateur (rôle au choix) |

**Login — body**

```json
{ "email": "admin@foodprice.local", "password": "Password123!" }
```

**Réponse**

```json
{
  "success": true,
  "data": {
    "accessToken": "eyJ...",
    "refreshToken": "...",
    "expiresIn": 86400000,
    "user": { "id": 1, "email": "...", "role": "ADMIN" }
  }
}
```

**Signup — `POST /auth/signup` (201)**

```json
{
  "email": "user@example.com",
  "password": "min8chars",
  "fullName": "Nom Complet",
  "phone": "+245..."
}
```

- `phone` optionnel ; pas de champ `role` (toujours `USER`)
- Erreurs : `409` `EMAIL_ALREADY_EXISTS` ; `429` `RATE_LIMIT_EXCEEDED`
- Audit : `SELF_REGISTER`

## Produits & marchés (public lecture)

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/products` | Public |
| GET | `/products/{id}` | Public |
| GET | `/markets` | Public |
| POST | `/admin/products` | ADMIN |
| PUT | `/admin/products/{id}` | ADMIN |
| DELETE | `/admin/products/{id}` | ADMIN |
| POST | `/admin/markets` | ADMIN |

**Produit — champ `imageUrl` (nullable)**

- Présent sur `ProductResponse` et accepté sur `ProductRequest` (create/update).
- Si non null, doit commencer par `/uploads/products/` sinon `422` `PRODUCT_IMAGE_URL_INVALID`.
- Flux typique : `POST /uploads/product-image` → récupérer `url` → l’envoyer dans `imageUrl` du create/update produit.

## Uploads

| Méthode | Path | Rôle | Description |
|---------|------|------|-------------|
| POST | `/uploads/price-photo` | USER+ | Photo de preuve relevé (`multipart` part `file`) |
| POST | `/uploads/product-image` | ADMIN | Image catalogue produit (`multipart` part `file`) |

**Réponse commune**

```json
{ "success": true, "data": { "url": "/uploads/products/2026/12/<uuid>.jpg" } }
```

- Types acceptés : `image/jpeg`, `image/png`, `image/webp` (magic bytes contrôlés).
- Stockage produit : `/uploads/products/YYYY/MM/<uuid>.ext`
- Stockage preuve prix : `/uploads/prices/YYYY/MM/<uuid>.ext`
- Lecture publique des fichiers : `GET /uploads/**`

## Prix (consultation)

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/prices/today?productId=&cityId=` | Public |
| GET | `/prices/compare?productId=&cityId=&lat=&lng=` | Public |
| GET | `/prices/history?productId=&marketId=&days=` | Public |
| GET | `/prices/forecast?productId=&marketId=&horizonDays=` | Public |
| POST | `/prices/basket/compare` | Auth |

### Prévision — `GET /prices/forecast`

Régression linéaire sur l’historique approuvé. Horizon défaut **14** j (max **30** via `horizonDays`).

Si moins de **4** points journaliers :

```http
→ 422 code FORECAST_INSUFFICIENT_HISTORY
```

## Collecteur

| Méthode | Path | Rôle |
|---------|------|------|
| POST | `/collector/prices` | COLLECTOR+ |
| GET | `/collector/prices/pending` | COLLECTOR+ |
| GET | `/collector/assignments/today` | COLLECTOR+ |

**Soumission prix**

```json
{
  "productId": 1,
  "marketId": 1,
  "price": 85.5,
  "unit": "kg",
  "priceDate": "2026-05-16",
  "comment": "Relevé terrain"
}
```

## Validation

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/admin/validations/pending` | VALIDATOR+ |
| GET | `/admin/validations/anomalies` | VALIDATOR+ |
| POST | `/admin/validations/{id}/approve` | VALIDATOR+ |
| POST | `/admin/validations/{id}/reject` | VALIDATOR+ |
| POST | `/admin/validations/{id}/correct` | VALIDATOR+ |

## Ruptures de stock (Phase 2)

| Méthode | Path | Rôle | Description |
|---------|------|------|-------------|
| GET | `/stock-shortages` | Public | Liste **paginée** (`PageResponse`, size max 50) |
| POST | `/stock-shortages` | USER+ | Signaler une rupture |
| PATCH | `/stock-shortages/{id}/confirm` | VALIDATOR+ | Confirmer (`CONFIRMED`, audit `STOCK_SHORTAGE_CONFIRMED`) |
| PATCH | `/stock-shortages/{id}/dismiss` | VALIDATOR+ | Clôturer (`DISMISSED`, audit `STOCK_SHORTAGE_DISMISSED`) |

```http
GET /api/v1/stock-shortages?page=0&size=20&marketId=&cityId=&status=REPORTED
→ 200 ApiResponse<PageResponse<StockShortageResponse>>
```

- `page` défaut `0`, `size` défaut `20`, **max 50**
- `status` défaut `REPORTED` si omis
- Shape page : `{ content, page, size, total, totalPages }`
- Confirm/dismiss déjà traités → `422` `STOCK_SHORTAGE_ALREADY_REVIEWED`

## API partenaire (env-only)

Auth : en-tête `X-API-Key`. Clés **uniquement via env/config** (jamais en dur ni DB en P0/P1). Table `partner_api_clients` présente, **non branchée**.

| Méthode | Path | Auth |
|---------|------|------|
| GET | `/partner/prices/today?cityId=` | `X-API-Key` |
| GET | `/partner/stock-shortages?cityId=` | `X-API-Key` |

```bash
export PARTNER_API_KEY=your-secret-key
# ou APP_PARTNER_API_KEYS_0 / app.partner.api-keys[n]
```

Profil **prod** : démarrage refusé si aucune clé configurée. Détail : `docs/PHASE2.md`.

## Administration

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/admin/stats/dashboard` | ANALYST+ |
| GET | `/admin/assignments` | ADMIN |
| POST | `/admin/assignments` | ADMIN |
| PUT | `/admin/assignments/{id}` | ADMIN |
| GET | `/admin/export/csv` | ANALYST+ |
| GET | `/admin/export/pdf` | ANALYST+ |
| GET | `/admin/users` | ADMIN |
| POST | `/admin/users` | ADMIN |
| GET | `/admin/audit-logs` | ADMIN |

### Assignations collecteur — `/admin/assignments`

```http
GET  /api/v1/admin/assignments?page=0&size=20&collectorId=&marketId=&active=
POST /api/v1/admin/assignments
{ "collectorId", "marketId", "startDate", "endDate?" }
PUT  /api/v1/admin/assignments/{id}
{ "marketId?", "startDate?", "endDate?", "active?" }  # active=false → soft-delete
```

Audits : `ASSIGNMENT_CREATE`, `ASSIGNMENT_UPDATE`, `ASSIGNMENT_DELETE` (quand `active` passe à `false`).  
`GET /collector/assignments` et `/collector/assignments/today` inchangés.

### Stats dashboard — `GET /admin/stats/dashboard`

Rôles : `ANALYST`, `ADMIN`. Fenêtre semaine = **[J-6, J]** inclus (7 jours calendaires).

| Champ | Formule |
|-------|---------|
| `totalEntriesToday` | `COUNT(*)` sur `price_entries` où `price_date = J` (tous statuts) |
| `pendingValidations` | `COUNT(*)` où `status = 'PENDING'` |
| `anomaliesCount` | `COUNT(*)` où `status = 'PENDING'` et `confidence_score < 0.5` |
| `approvalRate` | Sur `[J-6, J]` : `ROUND(100 * COUNT(APPROVED) / COUNT(APPROVED\|REJECTED\|CORRECTED), 2)` ; `0` si dénominateur vide. `PENDING` exclus ; `CORRECTED` = traité non approuvé |
| `activeCollectors` | `COUNT(DISTINCT collector_id)` sur `price_entries` dans `[J-6, J]` |
| `activeMarketsToday` | `COUNT(DISTINCT market_id)` sur `price_entries` où `price_date = J` (tous statuts) — KPI « marchés actifs » pilote |
| `weeklyActiveUsers` | WAU : `COUNT(DISTINCT user_id)` sur `audit_logs` où `user_id IS NOT NULL` et `created_at >= début du jour J-6 (UTC)` (toute action audit, login inclus) |
| `topProductsByActivity` / `topMarketsByActivity` | Top 5 par nombre de relevés sur `[J-6, J]` |
| `priceAlerts` | `COUNT(*)` sur `alert_notifications` déclenchées le jour J |

## Utilisateur

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/users/me/baskets` | USER+ |
| GET | `/users/me/alerts` | USER+ |
| POST | `/users/me/change-password` | Auth |

## Exemple curl

```bash
TOKEN=$(curl -s -X POST http://localhost:8082/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@foodprice.local","password":"Password123!"}' \
  | jq -r '.data.accessToken')

curl -s "http://localhost:8082/api/v1/prices/today?productId=1&cityId=1" \
  -H "Authorization: Bearer $TOKEN"
```

Swagger UI (profil dev) : http://localhost:8082/swagger-ui.html
