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
| POST | `/auth/register` | ADMIN | Créer un utilisateur |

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

## Prix (consultation)

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/prices/today?productId=&cityId=` | Public |
| GET | `/prices/compare?productId=&cityId=&lat=&lng=` | Public |
| GET | `/prices/history?productId=&marketId=&days=` | Public |
| POST | `/prices/basket/compare` | Auth |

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

## Administration

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/admin/stats/dashboard` | ANALYST+ |
| GET | `/admin/export/csv` | ANALYST+ |
| GET | `/admin/export/pdf` | ANALYST+ |
| GET | `/admin/users` | ADMIN |
| POST | `/admin/users` | ADMIN |
| GET | `/admin/audit-logs` | ADMIN |

## Utilisateur

| Méthode | Path | Rôle |
|---------|------|------|
| GET | `/users/me/baskets` | USER+ |
| GET | `/users/me/alerts` | USER+ |
| POST | `/users/me/change-password` | Auth |

## Exemple curl

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@foodprice.local","password":"Password123!"}' \
  | jq -r '.data.accessToken')

curl -s "http://localhost:8080/api/v1/prices/today?productId=1&cityId=1" \
  -H "Authorization: Bearer $TOKEN"
```

Swagger UI (profil dev) : http://localhost:8080/swagger-ui.html
