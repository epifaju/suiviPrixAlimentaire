# PRD – Application de Suivi des Prix Alimentaires
**Version 2.0 – Optimisée pour développement avec Cursor AI**
*Mai 2025*

---

| Couche | Technologie |
|---|---|
| Stack Backend | Java 21 + Spring Boot 3.x + Spring Security + JWT |
| Base de données | PostgreSQL 16 + Flyway Migrations |
| Frontend | React 18 + Vite + Tailwind CSS + React Query v5 |
| Mobile | PWA + Capacitor (iOS/Android natif) |
| Infra cible | Serveur local ou VPS modeste (2 CPU, 4 GB RAM) |
| IDE / Assistant | Cursor AI (Claude Sonnet) |
| Langues UI | Français / Portugais (i18n via i18next) |

---

## Table des matières

1. [Vue d'ensemble & Contexte](#1-vue-densemble--contexte)
2. [Objectifs](#2-objectifs)
3. [Cibles & Personas](#3-cibles--personas)
4. [Portée Fonctionnelle](#4-portée-fonctionnelle)
5. [Architecture & Stack Technique](#5-architecture--stack-technique)
6. [Schéma Base de Données](#6-schéma-base-de-données)
7. [Architecture API REST](#7-architecture-api-rest)
8. [Sécurité & RBAC](#8-sécurité--rbac)
9. [Guide de Développement avec Cursor AI](#9-guide-de-développement-avec-cursor-ai)
10. [Exigences Non Fonctionnelles](#10-exigences-non-fonctionnelles)
11. [Roadmap](#11-roadmap)
12. [Critères d'Acceptation du MVP](#12-critères-dacceptation-du-mvp)
13. [Indicateurs Clés de Succès (KPIs)](#13-indicateurs-clés-de-succès-kpis)
14. [Risques & Mitigation](#14-risques--mitigation)
- [Annexe – Prompt de Démarrage Cursor AI](#annexe--prompt-de-démarrage-cursor-ai)

---

## 1. Vue d'ensemble & Contexte

L'application de suivi des prix alimentaires est une plateforme web et mobile conçue pour collecter, valider, analyser et diffuser les prix quotidiens des produits alimentaires essentiels sur les marchés locaux.

Son objectif principal est d'améliorer la transparence des prix, d'aider les ménages à mieux acheter, de permettre aux petits commerçants et restaurateurs d'optimiser leurs approvisionnements, et d'offrir aux autorités et ONG un outil de surveillance de la vie chère et des tensions de marché.

### Vision Produit

Devenir la référence nationale de suivi des prix alimentaires de détail et de gros, avec une couverture progressive par ville, marché et produit. À terme, évoluer d'un simple service d'information vers une infrastructure de marché connectant consommateurs, commerçants, institutions et systèmes d'aide à la décision.

---

## 2. Objectifs

### Objectifs Business

- Créer une source fiable et quotidienne d'information sur les prix des produits essentiels.
- Accroître l'usage régulier de l'application par les ménages, détaillants et restaurateurs.
- Construire une base de données exploitable pour des services premium B2B ou institutionnels (dashboards, rapports, alertes avancées).
- Préparer des extensions futures : disponibilité produits, place de marché, prévisions.

### Objectifs Utilisateur

- Savoir où acheter un produit alimentaire au meilleur prix aujourd'hui.
- Suivre l'évolution du prix d'un produit dans le temps.
- Recevoir une alerte lorsqu'un produit dépasse un seuil ou devient moins cher dans une zone donnée.
- Comparer le coût d'un panier type selon plusieurs marchés.
- Avoir confiance dans la qualité des prix affichés grâce à la validation et au niveau de fiabilité.

---

## 3. Cibles & Personas

### Cibles Principales

- Ménages urbains et périurbains
- Petits restaurateurs
- Revendeurs et détaillants
- Collecteurs de prix terrain

### Cibles Secondaires

- ONG et associations de consommateurs
- Municipalités
- Ministères ou observatoires économiques
- Chercheurs, bailleurs, programmes agricoles et alimentaires

### Personas

| Persona | Profil | Besoin principal | Contraintes |
|---|---|---|---|
| Mère de famille urbaine | 34 ans, foyer, budget limité | Comparer rapidement les marchés, alertes simples | Peu de temps, déplacements coûteux |
| Petit restaurateur | 42 ans, gérant de restaurant | Suivre tendances hebdo, comparer gros/détail | Variation rapide des prix, marges serrées |
| Collecteur de prix | 27 ans, agent terrain | Mode offline, saisie rapide, sync différée | Faible connectivité, risque erreurs terrain |
| Analyste institutionnel | 39 ans, ONG ou ministère | Dashboard, filtres, exports CSV/PDF, alertes | Besoin de données agrégées et fiables |

---

## 4. Portée Fonctionnelle

### 4.1 – Fonctionnalités MVP (Must Have)

| ID | Fonctionnalité | Description | Priorité |
|---|---|---|---|
| FR-01 | Catalogue produits | Gestion produits essentiels avec unités, variantes, conditionnement | Must |
| FR-02 | Référentiel marchés | Villes, quartiers, marchés, localisation GPS, horaires, type | Must |
| FR-03 | Saisie des prix | Saisie par collecteur : produit, marché, date, unité, photo optionnelle | Must |
| FR-04 | Validation des données | Règles de cohérence, détection écarts anormaux, statut, niveau de confiance | Must |
| FR-05 | Consultation prix du jour | Prix min/max/moyen par produit, marché, ville. Marché le moins cher en évidence | Must |
| FR-06 | Comparateur de marchés | Tri par prix, distance, fraîcheur de donnée et niveau de confiance | Must |
| FR-07 | Historique & tendances | Graphiques 7/30/90 jours. Indicateurs hausse/baisse/stable | Must |
| FR-08 | Panier personnalisé | Panier multi-produits avec coût estimé par marché et comparaison | Must |
| FR-09 | Alertes utilisateurs | Alertes seuil de prix, variation, produit moins cher dans une zone | Should |
| FR-10 | Dashboard admin | Gestion produits, marchés, utilisateurs, règles, anomalies, rapports | Must |
| FR-11 | Workflow validation | Validation multi-niveaux : Collecteur → Validateur → Admin | Must |
| FR-12 | Rôles & permissions | 6 rôles distincts avec RBAC complet (Spring Security) | Must |
| FR-13 | Export données | Export CSV et PDF des agrégats et historiques | Should |
| FR-14 | Gestion anomalies | Signalement et traitement des données suspectes | Should |
| FR-15 | Audit log | Journalisation complète des actions sensibles | Must |

### 4.2 – Fonctionnalités V2 (Phase suivante)

- Contribution communautaire contrôlée par les utilisateurs finaux.
- Mode SMS/USSD pour consultation rapide sur téléphones basiques.
- Signalement de rupture de stock en temps réel.
- Dashboard institutionnel avec cartes de chaleur (Heatmap).
- Score de volatilité par produit et marché.
- Export API REST pour partenaires institutionnels.
- Prévisions de prix basées sur tendances historiques (ML simple).

### 4.3 – Parcours Utilisateurs Clés

**Parcours 1 – Consulter le produit le moins cher**
1. L'utilisateur ouvre l'application.
2. Il sélectionne un produit (ex. le riz).
3. Il choisit sa ville ou son quartier.
4. L'application affiche les marchés classés du moins cher au plus cher.
5. L'utilisateur consulte le détail, la date de collecte et le niveau de confiance.
6. Il peut enregistrer une alerte ou ajouter le produit à son panier.

**Parcours 2 – Créer un panier type**
1. L'utilisateur sélectionne plusieurs produits et indique les quantités.
2. Le système calcule le coût total par marché.
3. L'utilisateur identifie le marché le plus économique.
4. Il peut suivre l'évolution de son panier dans le temps.

**Parcours 3 – Saisie de prix terrain**
1. Le collecteur se connecte et choisit le marché du jour.
2. Il renseigne les prix par produit.
3. Les données sont marquées "à valider".
4. Le système applique des contrôles de cohérence automatiques.
5. Le validateur confirme, corrige ou rejette les valeurs suspectes.

---

## 5. Architecture & Stack Technique

### 5.1 – Vue d'ensemble

L'application suit une architecture 3-tiers optimisée pour fonctionner sur matériel modeste. Le frontend React communique exclusivement via une API REST sécurisée (JWT) avec le backend Spring Boot, qui persiste toutes les données dans PostgreSQL.

```
[React PWA / Mobile]  ──HTTP/JWT──►  [Spring Boot API]  ──JPA──►  [PostgreSQL 16]
       │                                     │
       │                              [Caffeine Cache]
       │                              [Flyway Migrations]
       │                              [Spring Scheduler]
       ▼
[Web Push / Email / SMS]
```

### 5.2 – Stack Recommandée

| Couche | Technologie | Version | Justification |
|---|---|---|---|
| Backend – Core | Spring Boot | 3.3.x | Maturité, écosystème riche, excellent support JWT/RBAC |
| Backend – Sécurité | Spring Security + JWT | 6.x + jjwt 0.12 | RBAC fin, stateless, standard industriel |
| Backend – Langage | Java | 21 LTS | Virtual threads (Loom), performance améliorée |
| Base de données | PostgreSQL | 16 | Robustesse, JSONB, Full-text search, Window functions |
| Migrations DB | Flyway | 10.x | Versioning migrations, rollback, audit |
| Frontend – Framework | React | 18.3 | Composants réactifs, large écosystème |
| Frontend – Build | Vite | 5.x | Build ultra-rapide, HMR, optimisé dev |
| Frontend – Style | Tailwind CSS | 3.x | Utility-first, responsive mobile natif |
| Frontend – Data | React Query (TanStack) | v5 | Cache intelligent, sync état serveur |
| Frontend – Routes | React Router | v6 | Navigation SPA, protected routes |
| Graphiques | Recharts | 2.x | Léger, composable, adapté tendances |
| Mobile | PWA + Capacitor | 3.x | Installation native iOS/Android sans store |
| i18n | i18next + react-i18next | latest | Support FR/PT, pluralisation, lazy-loading |
| API Docs | Springdoc OpenAPI (Swagger) | 2.x | Documentation auto, test interactif |
| Tests Backend | JUnit 5 + Testcontainers | latest | Tests d'intégration avec vraie DB |
| Tests Frontend | Vitest + Testing Library | latest | Tests rapides, compatible Vite |
| Containerisation | Docker + Docker Compose | latest | Déploiement reproductible |
| Cache | Caffeine (in-process) | 3.x | Cache léger sans Redis pour départ |
| Notifications Push | Web Push (VAPID) | standard | Alertes navigateur sans coût infra |
| Export | iText / OpenCSV | latest | PDF et CSV professionnels côté backend |

---

## 6. Schéma Base de Données

### 6.1 – Tables Principales

Toutes les migrations sont versionnées avec Flyway (`V1__init.sql` → `V15__...`). Le schéma est conçu pour la performance sur données temporelles (prix).

| Table | Description | Colonnes clés |
|---|---|---|
| `users` | Comptes utilisateurs et authentification | id, email, password_hash, role, is_active, created_at |
| `products` | Catalogue des produits suivis | id, name, category, unit, variants (JSONB), is_active |
| `markets` | Référentiel des marchés | id, name, city_id, lat, lng, schedule (JSONB), market_type, is_active |
| `cities` | Villes couvertes par l'application | id, name, region, country_code |
| `price_entries` | Relevés de prix (table principale) | id, product_id, market_id, collector_id, price, unit, price_date, status, confidence_score |
| `price_validations` | Historique des validations | id, entry_id, validator_id, action, note, validated_at |
| `baskets` | Paniers utilisateurs personnalisés | id, user_id, name, items (JSONB), created_at |
| `alerts` | Alertes prix configurées | id, user_id, product_id, market_id, threshold_type, threshold_value, is_active |
| `alert_notifications` | Historique des notifications envoyées | id, alert_id, triggered_at, price_value, channel, sent_at |
| `audit_logs` | Journal d'audit des actions sensibles | id, user_id, action, entity_type, entity_id, payload (JSONB), ip_address, created_at |
| `validation_rules` | Règles de détection d'anomalies | id, product_id, rule_type, threshold_pct, is_active, created_by |
| `collector_assignments` | Assignations collecteur → marché | id, collector_id, market_id, start_date, end_date, is_active |

### 6.2 – Indexes de Performance

Les index suivants sont critiques pour les performances des requêtes fréquentes :

```sql
-- Consultation prix du jour
CREATE INDEX idx_price_entries_product_market_date
  ON price_entries(product_id, market_id, price_date DESC);

-- Workflow de validation
CREATE INDEX idx_price_entries_status_date
  ON price_entries(status, price_date);

-- Vue collecteur
CREATE INDEX idx_price_entries_collector_date
  ON price_entries(collector_id, price_date);

-- Traitement alertes
CREATE INDEX idx_alerts_user_active
  ON alerts(user_id, is_active);

-- Historique audit
CREATE INDEX idx_audit_logs_user_date
  ON audit_logs(user_id, created_at DESC);
```

### 6.3 – Exemple Migration Flyway

```sql
-- V1__init_users_and_roles.sql
CREATE TYPE user_role AS ENUM (
  'VISITOR', 'USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN'
);

CREATE TABLE users (
  id          BIGSERIAL PRIMARY KEY,
  email       VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role        user_role NOT NULL DEFAULT 'USER',
  full_name   VARCHAR(255),
  is_active   BOOLEAN NOT NULL DEFAULT TRUE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

---

## 7. Architecture API REST

### 7.1 – Conventions

- **Base URL** : `/api/v1`
- **Authentification** : `Bearer <JWT>` dans le header `Authorization`
- **Format** : JSON (UTF-8)
- **Pagination** : `?page=0&size=20&sort=field,direction`
- **Codes HTTP** : `200` / `201` / `400` / `401` / `403` / `404` / `409` / `422` / `500`
- **Versioning** dans l'URL pour éviter les breaking changes

### 7.2 – Endpoints par Domaine

| Méthode | Endpoint | Rôle requis | Description |
|---|---|---|---|
| POST | `/api/v1/auth/login` | Public | Authentification, retourne access + refresh tokens |
| POST | `/api/v1/auth/refresh` | Public | Renouvellement du token JWT |
| POST | `/api/v1/auth/logout` | Authentifié | Invalidation du refresh token |
| GET | `/api/v1/products` | Public | Liste produits actifs (avec filtres) |
| POST | `/api/v1/admin/products` | Admin | Création d'un produit |
| PUT | `/api/v1/admin/products/{id}` | Admin | Modification d'un produit |
| GET | `/api/v1/markets` | Public | Liste marchés (filtres ville, type) |
| GET | `/api/v1/markets/{id}/prices/today` | Public | Prix du jour pour un marché |
| GET | `/api/v1/prices/compare` | Public | Comparaison marchés pour un produit |
| GET | `/api/v1/prices/history` | Public | Historique prix (product_id + market_id) |
| POST | `/api/v1/collector/prices` | Collecteur+ | Saisie d'un relevé de prix |
| GET | `/api/v1/collector/assignments` | Collecteur+ | Marchés assignés au collecteur |
| GET | `/api/v1/admin/validations/pending` | Validateur+ | File d'attente validation |
| POST | `/api/v1/admin/validations/{id}/approve` | Validateur+ | Approbation d'un relevé |
| POST | `/api/v1/admin/validations/{id}/reject` | Validateur+ | Rejet avec motif |
| GET | `/api/v1/users/me/baskets` | Inscrit+ | Paniers de l'utilisateur |
| POST | `/api/v1/users/me/baskets` | Inscrit+ | Création d'un panier |
| GET | `/api/v1/users/me/alerts` | Inscrit+ | Alertes configurées |
| POST | `/api/v1/users/me/alerts` | Inscrit+ | Création d'une alerte |
| GET | `/api/v1/admin/reports/summary` | Admin+ | Rapport agrégé avec statistiques |
| GET | `/api/v1/admin/reports/export/csv` | Admin+ | Export CSV des données |
| GET | `/api/v1/admin/reports/export/pdf` | Admin+ | Export PDF du rapport |
| GET | `/api/v1/admin/audit-logs` | Admin | Journal d'audit |

### 7.3 – Exemple de DTO

```java
// PriceEntryRequest.java
public record PriceEntryRequest(
    @NotNull Long productId,
    @NotNull Long marketId,
    @NotNull @Positive BigDecimal price,
    @NotBlank String unit,
    @NotNull LocalDate priceDate,
    String comment,
    String photoUrl
) {}

// PriceEntryResponse.java
public record PriceEntryResponse(
    Long id,
    String productName,
    String marketName,
    BigDecimal price,
    String unit,
    LocalDate priceDate,
    String status,
    Double confidenceScore,
    String collectorName,
    LocalDateTime createdAt
) {}
```

---

## 8. Sécurité & RBAC

### 8.1 – Rôles & Permissions

| Rôle | Capacités principales | Token expiry |
|---|---|---|
| `VISITOR` | Consulter les prix publics, comparer, rechercher (sans auth) | N/A |
| `USER` | Créer alertes, paniers, favoris, historique personnel | 7 jours |
| `COLLECTOR` | Saisir les prix, modifier ses brouillons, voir ses assignations | 24h |
| `VALIDATOR` | Vérifier, approuver ou corriger les relevés de tous les collecteurs | 24h |
| `ANALYST` | Consulter dashboards avancés, rapports, exports en lecture seule | 7 jours |
| `ADMIN` | Gérer référentiels, utilisateurs, règles de validation, exports, audit | 4h |

### 8.2 – Recommandations de Sécurité

- **Refresh token rotation** : chaque renouvellement invalide l'ancien token.
- **Rate limiting** : Spring Boot + Bucket4j (100 req/min par IP pour routes publiques).
- **Validation des entrées** : Spring Validation (`@Valid`) sur tous les DTOs.
- **CORS restrictif** : liste blanche des origines autorisées en production.
- **Audit log** : toutes les modifications de prix, validations et actions admin sont journalisées.
- **Password hashing** : BCrypt avec coût 12.
- **HTTPS obligatoire** en production (Let's Encrypt ou certificat auto-signé en LAN).

### 8.3 – Configuration Spring Security (extrait)

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(s -> s.sessionCreationPolicy(STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/v1/auth/**", "/api/v1/products", "/api/v1/markets",
                             "/api/v1/prices/**").permitAll()
            .requestMatchers("/api/v1/collector/**").hasAnyRole("COLLECTOR","VALIDATOR","ADMIN")
            .requestMatchers("/api/v1/admin/**").hasAnyRole("VALIDATOR","ADMIN")
            .anyRequest().authenticated()
        )
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
}
```

---

## 9. Guide de Développement avec Cursor AI

### 9.1 – Organisation du Projet

```
food-price-tracker/
├── .cursorrules                    ← Instructions Cursor AI (voir §9.2)
├── docker-compose.yml
├── backend/
│   └── src/main/java/com/foodprice/
│       ├── config/                 (Security, JWT, CORS, Cache)
│       ├── controller/             (REST Controllers)
│       ├── service/                (Business logic)
│       ├── repository/             (JPA Repositories)
│       ├── entity/                 (JPA Entities)
│       ├── dto/                    (Request/Response DTOs)
│       ├── mapper/                 (MapStruct Mappers)
│       ├── exception/              (Custom Exceptions + Handler)
│       └── scheduler/              (Alertes, rapports auto)
│   └── src/main/resources/
│       └── db/migration/           (Flyway V1__...sql → V15__...sql)
└── frontend/
    └── src/
        ├── api/                    (hooks React Query par domaine)
        ├── components/             (ui/, forms/, charts/, layout/)
        ├── pages/                  (Home, Market, Product, Admin)
        ├── store/                  (Zustand – auth, basket, filters)
        ├── utils/                  (formatters, validators, constants)
        ├── i18n/                   (fr.json, pt.json)
        └── types/                  (TypeScript interfaces)
```

### 9.2 – Fichier `.cursorrules` (à la racine du projet)

```markdown
# Food Price Tracker – Cursor AI Rules

## Stack
- Backend : Java 21, Spring Boot 3.3, PostgreSQL 16, Flyway
- Frontend : React 18, Vite 5, Tailwind CSS 3, React Query v5
- Auth : JWT (jjwt 0.12), Spring Security 6
- i18n : i18next (langues : fr, pt)

## Conventions Backend
- Toujours retourner des DTOs, jamais des Entities directement
- Utiliser @Transactional sur les méthodes de Service
- Lever des exceptions custom (ResourceNotFoundException, DuplicatePriceException, etc.)
- Chaque Controller doit avoir @PreAuthorize pour les routes protégées
- Migrations Flyway : nommage strict V{N}__{description_snake_case}.sql
- Utiliser MapStruct pour les mappings Entity ↔ DTO
- Pagination : toujours utiliser Pageable pour les listes

## Conventions Frontend
- Un fichier de hook par domaine dans src/api/ (useProducts.ts, usePrices.ts, useMarkets.ts)
- Composants : PascalCase, fichiers : PascalCase.tsx
- Éviter useEffect pour la récupération de données – utiliser React Query
- Toujours typer les props avec TypeScript (pas de any)
- i18n : utiliser useTranslation() pour tous les textes visibles
- Tailwind uniquement pour le style, pas de CSS inline
- État global : Zustand (auth, basket, selectedCity)

## Qualité
- Chaque service backend doit avoir un test JUnit 5
- Couvrir les cas d'erreur (404, 409, 422) dans les tests
- Documenter les endpoints avec @Operation (Springdoc)
```

### 9.3 – Plan de Développement (11 étapes)

| Étape | Titre | Livrables principaux | Durée est. |
|---|---|---|---|
| 1 | Setup & Infrastructure | Projet Spring Boot + React créés, Docker Compose, CI basique, `.cursorrules` | 2-3 j |
| 2 | Base de données & Migrations | Flyway V1-V8 : toutes tables créées, indexes, données de test | 2-3 j |
| 3 | Auth & Sécurité | JWT login/refresh/logout, RBAC 6 rôles, endpoints protégés, rate limiting | 3-4 j |
| 4 | Référentiels (Produits & Marchés) | CRUD complet produits/marchés/villes, APIs publiques paginées | 2-3 j |
| 5 | Saisie & Validation des Prix | Workflow collecteur→validateur, règles d'anomalie, audit log | 4-5 j |
| 6 | Consultation & Comparaison | API prix du jour, comparateur marchés, endpoint historique | 3-4 j |
| 7 | Frontend Core | Layout, auth UI, navigation, pages prix/marchés/produits, i18n FR/PT | 5-6 j |
| 8 | Graphiques & Tendances | Recharts intégré, courbes historiques, indicateurs hausse/baisse | 2-3 j |
| 9 | Panier & Alertes | Panier multi-produits, alertes configurables, notifications Web Push | 3-4 j |
| 10 | Dashboard Admin & Exports | Dashboard complet, export CSV/PDF, gestion utilisateurs | 4-5 j |
| 11 | PWA, Tests & Déploiement | Service Worker, offline partiel, tests JUnit/Vitest, Docker prod | 3-4 j |

**Durée totale estimée MVP : 8 à 10 semaines** (selon disponibilité et niveau d'expérience)

---

## 10. Exigences Non Fonctionnelles

### Performance

- Chargement vue principale : **< 3 secondes** sur connexion mobile 3G.
- Requêtes comparaison marchés : **< 2 secondes** pour données standard.
- Cache Caffeine pour les prix du jour (TTL 5 min) et catalogue produits (TTL 1h).
- Pagination obligatoire sur toutes les listes (max 50 éléments / page).

### Disponibilité & Résilience

- Disponibilité cible : **99,5%** (hors maintenance planifiée).
- Dégradation gracieuse : si backend indisponible, afficher les données en cache local.
- Health check endpoint : `GET /actuator/health` (Spring Actuator).
- Backup PostgreSQL automatique : cron quotidien via `pg_dump`.

### Qualité des Données

- Détection des **doublons** : même produit + marché + collecteur + heure (± 30 min).
- Détection des **valeurs aberrantes** : écart > 50% par rapport à la médiane des 7 derniers jours.
- **Versionnement** des corrections : conserver l'entrée originale avec statut `CORRECTED`.
- **Horodatage UTC** pour toutes les soumissions et validations.

### Accessibilité & UX Mobile

- **3 clics maximum** pour trouver le meilleur prix d'un produit.
- Couleurs interprétables : 🟢 vert (baisse), 🔴 rouge (hausse), ⚪ gris (stable).
- Support complet **offline** pour saisie collecteur (PWA + IndexedDB).
- Interface testée sur Android 8+ et iOS 14+ (viewport 360px minimum).
- Contraste **WCAG AA** minimum sur tous les textes.

---

## 11. Roadmap

| Phase | Durée | Objectif | Critères de succès |
|---|---|---|---|
| **Phase 0 – Cadrage** | 2-3 semaines | Choix produits/marchés pilotes, design UX, protocole collecte, `.cursorrules` configuré | Maquettes validées, DB schema finalisé |
| **Phase 1 – MVP** | 8-10 semaines | Auth, référentiels, saisie, validation, consultation, comparateur, historique, alertes basiques, dashboard admin | Tous critères d'acceptation MVP remplis |
| **Phase 2 – Extension** | 6-8 semaines | Panier type, export CSV/PDF, dashboard institutionnel, statistiques avancées, mode offline partiel | 50+ utilisateurs actifs, 10+ marchés couverts |
| **Phase 3 – Scale** | Selon adoption | SMS/USSD, contribution communautaire, API partenaires, prévisions ML, ruptures de stock | Partenariats institutionnels signés |

---

## 12. Critères d'Acceptation du MVP

Le MVP sera considéré comme prêt si **TOUS** ces critères sont vérifiés :

| # | Critère d'acceptation | Vérifié par |
|---|---|---|
| 1 | Un administrateur peut créer, modifier et désactiver des produits et marchés | Test manuel + test JUnit |
| 2 | Un collecteur peut saisir des prix sur mobile (PWA) en mode connecté | Test E2E Playwright |
| 3 | Un validateur peut approuver ou rejeter un relevé avec motif | Test manuel + audit log |
| 4 | Un utilisateur peut consulter les prix du jour par produit et marché | Test API + UI |
| 5 | Un utilisateur peut comparer au moins 3 marchés pour un produit | Test UI |
| 6 | Un utilisateur peut voir une tendance sur 30 jours (graphique) | Test UI Recharts |
| 7 | Un utilisateur peut créer au moins une alerte de prix | Test API + notification |
| 8 | Toutes les actions critiques sont journalisées dans `audit_logs` | Vérification BDD |
| 9 | L'API est documentée et testable via Swagger UI (`/swagger-ui.html`) | Inspection manuelle |
| 10 | Le déploiement Docker Compose démarre en moins de 2 minutes | Test CI/CD |

---

## 13. Indicateurs Clés de Succès (KPIs)

### KPIs Produit

- Nombre d'utilisateurs actifs hebdomadaires (WAU).
- Taux de rétention à 30 jours.
- Nombre moyen de consultations par session.
- Nombre d'alertes créées et déclenchées.
- Nombre de paniers comparés.

### KPIs Data Quality

- Nombre de relevés collectés par jour *(objectif : > 50/jour dès Phase 1)*.
- Taux de validation des relevés *(objectif : > 80%)*.
- Taux d'anomalies détectées et traitées.
- Fraîcheur moyenne de la donnée affichée *(objectif : < 24h)*.

### KPIs Impact

- Écart moyen détecté entre marchés pour un même produit.
- Nombre de produits surveillés avec volatilité élevée.
- Nombre de rapports exploités par des institutions.
- Nombre d'utilisateurs déclarant avoir changé leur lieu d'achat grâce à l'application.

---

## 14. Risques & Mitigation

| Risque | Impact | Probabilité | Mitigation |
|---|---|---|---|
| Données incomplètes ou non fiables | Élevé | Élevée | Workflow validation multi-niveaux, affichage date/heure collecte, niveau de confiance visible |
| Faible discipline de collecte quotidienne | Élevé | Moyenne | Assignations formelles, gamification simple (score collecteur), alertes données manquantes |
| Hétérogénéité des unités de mesure | Moyen | Élevée | Dictionnaire produits/unités normalisé, validation côté backend (@Valid) |
| Faible connectivité terrain | Moyen | Élevée | Mode offline PWA + IndexedDB, synchronisation différée automatique |
| Faible adoption initiale | Élevé | Moyenne | Lancement concentré sur peu de produits/marchés, UX mobile optimale, démonstration valeur rapide |
| Scalabilité sur matériel modeste | Moyen | Faible | Cache Caffeine, pagination stricte, requêtes optimisées, monitoring via Spring Actuator |

---

## Annexe – Prompt de Démarrage Cursor AI

Utiliser ce prompt dans Cursor AI pour démarrer chaque session de développement :

> Je développe une application de suivi des prix alimentaires. Stack : Java 21 + Spring Boot 3.3 + PostgreSQL 16 + Flyway (backend), React 18 + Vite + Tailwind CSS + React Query v5 (frontend). Auth JWT avec Spring Security 6, RBAC 6 rôles. L'app doit fonctionner sur matériel modeste. Respecte les conventions définies dans `.cursorrules`. Actuellement sur l'**étape [N] : [description]**. Aide-moi à implémenter **[fonctionnalité spécifique]**.

---

*PRD v2.0 – Application de Suivi des Prix Alimentaires – Généré Mai 2025*
