# Phase 2 — Communauté, ruptures, partenaires, prévisions

Fonctionnalités PRD §4.2 (hors SMS/USSD).

## Migration V17

- `price_entries.source` : `COLLECTOR` | `COMMUNITY`
- Table `stock_shortage_reports`
- Table `partner_api_clients` (**non branchée en P0** — auth partenaire via config/env uniquement)

## API

| Méthode | Route | Auth | Description |
|---------|-------|------|-------------|
| POST | `/api/v1/community/prices` | JWT USER+ | Contribution communautaire (5/jour) |
| GET | `/api/v1/stock-shortages` | Public | Liste ruptures (**List**, non paginée — compat FE) |
| POST | `/api/v1/stock-shortages` | JWT USER+ | Signaler une rupture |
| PATCH | `/api/v1/stock-shortages/{id}/confirm` | VALIDATOR+ | Confirmer (status `CONFIRMED`, audit `STOCK_SHORTAGE_CONFIRMED`) |
| PATCH | `/api/v1/stock-shortages/{id}/dismiss` | VALIDATOR+ | Clôturer (status `DISMISSED`, audit `STOCK_SHORTAGE_DISMISSED`) |
| GET | `/api/v1/prices/forecast` | Public | Prévision linéaire 14j |
| GET | `/api/v1/insights/public` | Public | Observatoire agrégé |
| GET | `/api/v1/insights/volatility` | Public | Top volatilité (30 j) |
| GET | `/api/v1/insights/heatmap?cityId=` | Public | Carte produit × marché (7 j) |
| GET | `/api/v1/partner/prices/today` | `X-API-Key` | Export partenaire |
| GET | `/api/v1/partner/stock-shortages` | `X-API-Key` | Ruptures pour partenaires |

## Clé API partenaire (env-only)

Aucune clé n’est commitée. Liste vide par défaut.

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
- Table `partner_api_clients` : schéma présent, **pas d’auth DB en P0**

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

GET list reste `ApiResponse<StockShortageResponse[]>` (pas encore `PageResponse`) pour ne pas casser `useStockShortages`.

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
