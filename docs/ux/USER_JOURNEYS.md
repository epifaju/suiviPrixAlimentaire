# Parcours utilisateurs — FOOD-PRICE-UX-AUDIT-001

**Statuts:** EXIST = livré et atteignable · LIMITATION = livré avec friction UX · ABSENT = non livré / non atteignable depuis l’UI attendue  
**Preuve:** code-evidence + live PARTIAL (`:15174`, rôles COLLECTOR/ADMIN)

---

## VISITOR / ménage

| Étape | Statut | Détail |
|-------|--------|--------|
| Choisir ville + langue | EXIST | Navbar |
| Chercher produit (home / produits) | EXIST / LIMITATION | Search home: placeholder dominant (label visible non confirmé sur Input hero) |
| Comparer prix marchés | EXIST | `/prix/:id` + tris + FreshnessBadge |
| Voir historique | EXIST | `/historique/...` |
| Détail marché + rupture | EXIST | `/marche/:id` |
| Panier comparaison | EXIST | `/panier` |
| Observatoire | EXIST | `/observatoire` |
| Contribuer | EXIST | `/contribuer` |
| Connexion / inscription | EXIST / LIMITATION | Erreurs toast; pas d’error summary focusable |
| Page 404 explicite | ABSENT | `*` → redirect `/` |

## USER inscrit

| Étape | Statut | Détail |
|-------|--------|--------|
| Voir profil | EXIST | `/profil` |
| Gérer alertes | LIMITATION | Route `/alertes` EXIST; profil dit « bientôt »; pas de lien profil → alertes |
| Push notifications | EXIST (composants PWA) | À valider live |

## COLLECTOR

| Étape | Statut | Détail |
|-------|--------|--------|
| Atteindre saisie depuis Navbar | ABSENT / LIMITATION | Pas d’entrée Navbar; doit connaître URL ou bookmark |
| Saisie prix `/collecteur/saisie` | EXIST | Sous AdminLayout |
| Nav mobile admin/collecteur | ABSENT | Sidebar `hidden` &lt; md |

## VALIDATOR

| Étape | Statut | Détail |
|-------|--------|--------|
| Atteindre validations depuis Navbar | ABSENT / LIMITATION | Bouton Admin = ADMIN only |
| Valider / rejeter / corriger | EXIST | `/admin/validations` |
| Gérer ruptures | EXIST | `/admin/ruptures` |
| Nav mobile | ABSENT | Idem sidebar |

## ANALYST

| Étape | Statut | Détail |
|-------|--------|--------|
| Dashboard / export | EXIST | Routes présentes |
| Entrée Navbar | ABSENT / LIMITATION | Idem rôle |
| Nav mobile | ABSENT | |

## ADMIN

| Étape | Statut | Détail |
|-------|--------|--------|
| Entrée Navbar « Admin » | LIMITATION | Existe mais hardcodé EN; i18n manquante |
| CRUD référentiels | EXIST | produits, marchés, users, assignations, règles, audit |
| Nav mobile admin | ABSENT | P0 |

---

## Hypothèses (non live)

- Densité tactile réelle des tables admin sur 360px: **assumption** — overflow-x probable OK mais actions `size="sm"` à mesurer.  
- Contraste hero `text-white/80` sur dégradé primary: **assumption** — vérifier WCAG en live.
