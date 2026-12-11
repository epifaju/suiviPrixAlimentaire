# Critères d’acceptation UX — FOOD-PRICE-UX-AUDIT-001

Critères **vérifiables** pour un futur redesign / sprint UX.  
**Ce document n’autorise pas l’implémentation.**  
Prérequis: MASTER **APPROVED** (aujourd’hui NOT APPROVED).

---

## AC-GLOBAL

| ID | Critère | Vérification |
|----|---------|--------------|
| AC-G1 | Viewport 360px: aucune action primaire inaccessible | Checklist manuelle + E2E mobile |
| AC-G2 | Cibles tactiles interactives ≥ 44×44 CSS px (ou hit-area) | Audit CSS / Playwright bounding box |
| AC-G3 | Aucun texte UI hardcodé hors i18n | Grep + revue fr.json/pt.json |
| AC-G4 | Contraste texte normal ≥ 4.5:1 (light; dark si supporté) | Axe / contrast checker **live** |
| AC-G5 | `prefers-reduced-motion`: pas d’animation bloquante | DevTools emulate |
| AC-G6 | Fraîcheur des prix visible là où un prix est affiché (badge ou date) | Parcours `/prix`, `/marche` |
| AC-G7 | États loading / empty / error / success définis sur pages listes | Revue composants |

## AC-NAV

| ID | Critère | Lié |
|----|---------|-----|
| AC-N1 | COLLECTOR atteint `/collecteur/saisie` en ≤2 taps depuis shell authentifié | UX-P0-002 |
| AC-N2 | VALIDATOR atteint validations idem | UX-P0-002 |
| AC-N3 | ANALYST atteint dashboard/export idem | UX-P0-002 |
| AC-N4 | Sur &lt; md, shell admin expose menu complet filtré par rôle | UX-P0-001 |
| AC-N5 | Libellés nav admin/workspace i18n fr+pt | UX-P1-001 |

## AC-USER

| ID | Critère | Lié |
|----|---------|-----|
| AC-U1 | Depuis `/profil`, chemin clair vers `/alertes` | UX-P1-002 |
| AC-U2 | Aucune mention « bientôt » pour une feature déjà routée | UX-P1-002 |

## AC-FORMS

| ID | Critère | Lié |
|----|---------|-----|
| AC-F1 | Submit invalide: focus déplacé vers résumé d’erreurs | UX-P1-003 |
| AC-F2 | Chaque erreur du résumé lie le champ (`href` / focus) | UX-P1-003 |
| AC-F3 | Erreurs inline + `aria-invalid` / `aria-describedby` | UX-P1-003 |
| AC-F4 | Champs avec label visible (pas placeholder seul) | UX-P2-003 |
| AC-F5 | Saisie collecteur: aucun label = clé i18n brute | UX-P1-006 |

## AC-NAV-MOBILE

| ID | Critère | Lié |
|----|---------|-----|
| AC-NM1 | À 360–390px: Auth/Admin/Logout non tronqués | UX-P1-007 |

## AC-A11Y-MODAL

| ID | Critère | Lié |
|----|---------|-----|
| AC-M1 | Dialog: nom accessible i18n pour fermeture | UX-P1-004 |
| AC-M2 | Focus trap + ESC + restore focus | UX-P2-004 |

## AC-DESIGN-SYSTEM

| ID | Critère |
|----|---------|
| AC-D1 | MASTER status = APPROVED documenté |
| AC-D2 | Tokens primary/secondary/accent = valeurs runtime Tailwind (ou migration planifiée) |
| AC-D3 | Dark mode: soit complet (tokens + UI), soit retiré (pas de classe `dark` orpheline) |

## AC-PERF / LOW-BANDWIDTH

| ID | Critère |
|----|---------|
| AC-P1 | Listes admin &gt; 100 lignes: pagination ou virtualisation (Pro Max react) |
| AC-P2 | Filtres recherche: debounce ou `useDeferredValue` |
| AC-P3 | Images catalogue: lazy + dimensions réservées (éviter CLS) |
