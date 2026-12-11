# Phase 2 — Communauté, ruptures, partenaires, prévisions

Fonctionnalités PRD §4.2 (hors SMS/USSD).

## Migration V17

- `price_entries.source` : `COLLECTOR` | `COMMUNITY`
- Table `stock_shortage_reports`
- Table `partner_api_clients` (clés via config pour le pilote)

## API

| Méthode | Route | Auth | Description |
|---------|-------|------|-------------|
| POST | `/api/v1/community/prices` | JWT (USER+) | Contribution communautaire (5/jour) |
| GET | `/api/v1/stock-shortages` | Public | Liste ruptures |
| POST | `/api/v1/stock-shortages` | JWT | Signaler une rupture |
| PATCH | `/api/v1/stock-shortages/{id}/dismiss` | VALIDATOR+ | Clôturer |
| GET | `/api/v1/prices/forecast` | Public | Prévision linéaire 14j |
| GET | `/api/v1/insights/public` | Public | Observatoire agrégé |
| GET | `/api/v1/insights/volatility` | Public | Top volatilité (30 j) |
| GET | `/api/v1/insights/heatmap?cityId=` | Public | Carte produit × marché (7 j) |
| GET | `/api/v1/partner/prices/today` | `X-API-Key` | Export partenaire |
| GET | `/api/v1/partner/stock-shortages` | `X-API-Key` | Ruptures pour partenaires |

## Clé API partenaire

```yaml
# application.yml
app:
  partner:
    api-keys:
      - fpt-pilot-partner-2026
```

En-tête : `X-API-Key: fpt-pilot-partner-2026`

Variable d'environnement : `PARTNER_API_KEY`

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
```

Tests E2E Phase 2 : `frontend/e2e/phase2.spec.ts`
