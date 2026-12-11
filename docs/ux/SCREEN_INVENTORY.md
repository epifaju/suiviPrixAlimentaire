# Inventaire des écrans — FOOD-PRICE-UX-AUDIT-001

**Source autoritative des routes:** `frontend/src/Step10App.tsx`  
**Preuve:** code-evidence + live PARTIAL sur `http://localhost:15174` (voir `UX_AUDIT.md` §4.1)

---

## Légende

| Colonne | Valeurs |
|---------|---------|
| Accès | Public / rôle minimum |
| Layout | `Layout` (public) / `AdminLayoutStep10` |
| Audit visuel | PARTIAL (360/390/768/1440 ; gaps listés dans UX_AUDIT) |

---

## Public

| Route | Page / composant | Layout | Notes UX |
|-------|------------------|--------|----------|
| `/` | `HomePage` | Layout | Hero search; placeholder search |
| `/produits` | `ProductSearchPage` | Layout | EmptyState filtres |
| `/prix/:productId` | `PriceComparisonPage` | Layout | Tri freshness/distance/price/confidence |
| `/historique/:productId/:marketId` | `PriceHistoryPage` | Layout | Historique |
| `/marche/:marketId` | `MarketDetailPage` | Layout | Signalement rupture |
| `/panier` | `BasketPage` | Layout | Panier local + saved |
| `/observatoire` | `InstitutionalInsightsPage` | Layout | Insights |
| `/contribuer` | `ContributePage` | Layout | Contribution |
| `/connexion` | `LoginPage` | Layout | Labels OK; erreurs toast |
| `/inscription` | `SignupPage` | Layout | Erreurs toast |
| `/403` | `ForbiddenPage` | Layout | EmptyState |
| `*` | Redirect `/` | — | Pas de page 404 dédiée |

## USER (minRole USER)

| Route | Page | Notes UX |
|-------|------|----------|
| `/profil` | `ProfilePage` | Affiche `alerts_coming_soon` (obsolète) |
| `/alertes` | `AlertsPage` → `AlertsPageContent` | Route existante; non liée depuis profil |

## COLLECTOR (minRole COLLECTOR)

| Route | Page | Layout | Notes UX |
|-------|------|--------|----------|
| `/collecteur/saisie` | `CollectorEntryPageStep11` | AdminLayoutStep10 | Entrée Navbar absente (non-ADMIN) |
| `/collecteur` | Redirect → saisie | — | |

## VALIDATOR

| Route | Page | Notes UX |
|-------|------|----------|
| `/admin/validations` | `ValidationPage` | Sidebar desktop only |
| `/admin/ruptures` | `StockShortagesAdminPage` | Idem |

## ANALYST

| Route | Page | Notes UX |
|-------|------|----------|
| `/admin/dashboard` | `DashboardPageStep10` | Idem |
| `/admin/export` | `ExportPage` | Idem |

## ADMIN

| Route | Page | Notes UX |
|-------|------|----------|
| `/admin` | Redirect → dashboard | |
| `/admin/produits` | `ProductsAdminPage` | CRUD + image |
| `/admin/marches` | `MarketsAdminPage` | |
| `/admin/utilisateurs` | `UsersAdminPage` | |
| `/admin/assignations` | `AssignmentsAdminPage` | |
| `/admin/regles` | `RulesAdminPage` | |
| `/admin/audit` | `AuditPage` | |

---

## Navigation globale

| Composant | Visibilité | Problème |
|-----------|------------|----------|
| `Navbar` links | Accueil, Produits, Panier, Observatoire, Contribuer | Pas de lien Alertes / Collecte / Espace métier |
| Bouton « Admin » | `hasMinRole(..., 'ADMIN')` uniquement | Texte hardcodé; exclut VALIDATOR/ANALYST/COLLECTOR |
| `SidebarStep10` | `hidden md:block` | **Aucune nav admin mobile** |
| Sélecteurs ville / langue | Navbar | Présents; labels aria i18n |

---

## Composants UX transverses (non-routes)

| Composant | Rôle |
|-----------|------|
| `FreshnessBadge` | Fraîcheur prix |
| `EmptyState` | Vide / erreur douce |
| `DataTable` | Tables admin (overflow-x) |
| `ThemeSync` | Toggle classe `dark` sans styles `dark:` |
| `PwaFooter` | Install PWA |
