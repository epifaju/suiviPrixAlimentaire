# Food Price Tracker

Plateforme de suivi des prix alimentaires essentiels sur les marchés locaux (Guinée-Bissau).  
Stack : **Java 21 / Spring Boot 3.3**, **React 18 / Vite 5**, **PostgreSQL 16**, déploiement **Docker**.

## Fonctionnalités

- Consultation et comparaison des prix du jour, historique 30 jours, panier multi-produits
- Saisie terrain par les collecteurs (PWA hors ligne + synchronisation)
- Validation des relevés (approbation, rejet, correction)
- Alertes prix et notifications push
- Administration : produits, marchés, utilisateurs, exports CSV/PDF, journal d'audit

## Prérequis

| Outil | Version |
|-------|---------|
| Docker & Docker Compose | 24+ |
| JDK (dev local) | 21 |
| Node.js (dev local) | 20+ |

## Installation rapide (production)

```bash
cp .env.prod.example .env.prod
# Éditer .env.prod : DB_USER, DB_PASS, JWT_SECRET (≥ 32 caractères)

docker compose -f docker-compose.prod.yml --env-file .env.prod down -v
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
```

`flyway-init` (one-shot) applique V1–V17 avant le backend — pas de hotfix manuel. Voir [docs/FLYWAY.md](docs/FLYWAY.md).

Application : **http://localhost** (nginx → API + SPA)  
Santé API : `curl http://localhost/actuator/health`

## Développement local

Stack Docker complète (recommandé, fresh inclus) :

```bash
docker compose down -v
docker compose up -d --build
```

Backend / frontend hors Docker (Postgres seul) :

```bash
docker compose up -d postgres
# puis bootstrap si volume vide : docker compose up flyway-init  (ou scripts/flyway-bootstrap.*)
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```

| Service | URL |
|---------|-----|
| Frontend (Docker) | http://localhost:15174 |
| Frontend (Vite dev) | http://localhost:5173 |
| API | http://localhost:8082 |
| Swagger | http://localhost:8082/swagger-ui.html |
| PostgreSQL | localhost:5434 |

## Variables d'environnement

| Variable | Description | Exemple |
|----------|-------------|---------|
| `DB_USER` | Utilisateur PostgreSQL | `foodprice` |
| `DB_PASS` | Mot de passe PostgreSQL | *(secret)* |
| `JWT_SECRET` | Clé HMAC JWT (≥ 32 car.) | *(secret)* |
| `JWT_EXPIRATION` | Durée access token (ms) | `86400000` |
| `PARTNER_API_KEY` | Clé API partenaire (**env-only** ; table `partner_api_clients` non branchée) | *(secret)* |
| `VITE_API_BASE_URL` | URL API frontend (build) | vide = même origine |

## Comptes de test (`V9__test_data.sql`)

Mot de passe commun : **`Password123!`**

| Email | Rôle |
|-------|------|
| `admin@foodprice.local` | ADMIN |
| `collector@foodprice.local` | COLLECTOR |
| `validator@foodprice.local` | VALIDATOR |

## Tests

```bash
cd backend && ./mvnw test
cd frontend && npm test   # Vitest + couverture ≥ 70 % (lib, store, pwa, chartUtils, UI de base)
```

**CI** : GitHub Actions (`.github/workflows/ci.yml`) — jobs `backend`, `frontend`, **`flyway-gate`** (bootstrap V1–V17), et **`e2e`** (Compose + smoke Playwright Chromium, seed V9, zéro secret). Voir [docs/FLYWAY.md](docs/FLYWAY.md#procédure--ci) et [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md#8-ci).
### Tests E2E (Playwright)

Prérequis : stack Docker démarrée (`docker compose up -d --build`). En CI, le job `e2e` fait `docker compose up -d --build --wait` puis le smoke (workers=1, Chromium).

```bash
cd frontend
npm install
npx playwright install chromium
E2E_BASE_URL=http://localhost:15174 E2E_API_URL=http://localhost:8082 npm run test:e2e
```

## Feuille de route post-MVP

| Priorité | Statut | Livrable |
|----------|--------|----------|
| **P1** — Règles admin | Fait | `/admin/regles` (CRUD sur `/api/v1/admin/rules`) |
| **P2** — Pilote GNB | Fait | `docs/PILOT.md`, migration `V16__pilot_guinea_bissau_enrichment.sql` |
| **P3** — E2E Playwright | Fait | `frontend/e2e/*.spec.ts` |
| **Phase 2** | En place | [docs/PHASE2.md](docs/PHASE2.md) — contribution, ruptures, prévisions, observatoire + heatmap, API partenaire (env-only) |
| **P4** | Scaffold | [docs/MOBILE.md](docs/MOBILE.md) — Capacitor minimal (sans stores) ; [docs/OUT_OF_SCOPE.md](docs/OUT_OF_SCOPE.md) — SMS/USSD hors scope |
| **Phase 3** | À planifier | SMS/USSD (hors scope actuel), plateformes natives locales, partenariats institutionnels (PRD §11) |

## Critères MVP (étape 11)

| # | Critère | Statut |
|---|---------|--------|
| 1 | Admin : CRUD produits / marchés | OK |
| 2 | Collecteur : saisie mobile PWA (hors ligne + sync) | OK |
| 3 | Validateur : approbation / rejet / correction | OK |
| 4 | Consultation des prix du jour | OK |
| 5 | Comparaison d’au moins 3 marchés | OK |
| 6 | Tendance 30 jours (graphique) | OK |
| 7 | Alertes de prix | OK |
| 8 | Journalisation des actions critiques (audit) | OK |
| 9 | API documentée (Swagger UI) | OK |
| 10 | Docker Compose prod démarre (< 2 min) | OK (`docker compose -f docker-compose.prod.yml up -d --build` ; `flyway-init` inclus) |

## Structure du projet

```
backend/          API Spring Boot, Flyway, tests JUnit
frontend/         SPA React, PWA, Vitest
docs/             API, déploiement, pilote, Phase 2, mobile, hors-scope
docker-compose.yml        Développement (+ flyway-init)
docker-compose.prod.yml   Production (+ flyway-init)
scripts/                  Bootstrap Flyway (V16 hotfix hors classpath)
```

## Documentation

- [Référence API](docs/API.md)
- [Guide de déploiement VPS](docs/DEPLOYMENT.md)
- [Flyway — bootstrap V16 / fresh](docs/FLYWAY.md)
- [Guide pilote Guinée-Bissau](docs/PILOT.md)
- [Phase 2](docs/PHASE2.md) — communauté, ruptures, API partenaire env-only
- [Mobile / Capacitor](docs/MOBILE.md) — scaffold PWA + Capacitor (pas de stores)
- [Hors scope](docs/OUT_OF_SCOPE.md) — SMS/USSD, stores, `partner_api_clients` non branchée

## Contribution

1. Fork & branche feature  
2. `./mvnw test` et `npm test` verts  
3. Pull request avec description et plan de test

## Licence

Projet académique / MVP — données à titre indicatif.
