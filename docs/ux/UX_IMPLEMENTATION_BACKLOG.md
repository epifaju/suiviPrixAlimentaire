# Backlog UX — FOOD-PRICE-UX-AUDIT-001

**Portée:** corrections UX et gaps d’expérience. **Pas d’implémentation dans cette mission.**  
**Rappel NON_REGRESSION:** nouvelles features = nouveaux fichiers; bugfixes = patches ciblés.

Légende effort: S ≤ 0.5 j · M ≤ 2 j · L &gt; 2 j  
Sévérité: P0 bloquant · P1 haute · P2 moyenne · P3 basse  
Risque régression: Low / Med / High

---

## A. Corrections UX (bugs / dette UX sur existant)

| ID | Page / zone | Profil | Sévérité | Effort | Risque | AC (résumé) |
|----|-------------|--------|----------|--------|--------|-------------|
| UX-P0-001 | AdminLayout / Sidebar | COLLECTOR+ | P0 | M | Med | Sur viewport ≤768px, navigation vers toutes les routes autorisées du rôle sans URL manuelle |
| UX-P0-002 | Navbar | COLLECTOR / VALIDATOR / ANALYST | P0 | M | Med | Entrée « espace métier » visible si `hasMinRole` ≥ COLLECTOR (pas seulement ADMIN); cible selon rôle |
| UX-P1-001 | Navbar | ADMIN | P1 | S | Low | Libellé i18n fr+pt; zéro littéral `"Admin"` |
| UX-P1-002 | ProfilePage | USER | P1 | S | Low | Section alertes: lien vers `/alertes` ou contenu réel; retirer `alerts_coming_soon` |
| UX-P1-003 | Login / Signup (+ pattern forms) | Public | P1 | M | Med | Après submit échoué: résumé focusable + erreurs inline liées (`aria-describedby`); Pro Max error summary |
| UX-P1-004 | Modal | Tous | P1 | S | Low | `aria-label` close/overlay via i18n fr+pt |
| UX-P1-005 | design-system MASTER | Tous | P1 | M | High* | MASTER aligné cursorrules/Tailwind **après approbation**; *risque High si forcé sans approbation |
| UX-P1-006 | CollectorEntry | COLLECTOR | P1 | S | Low | Labels date/commentaire i18n fr+pt (plus de clés `auth.collector_*` visibles) — **live** |
| UX-P1-007 | Navbar mobile | Public+ | P1 | M | Med | À 360–390: actions Auth/Admin non tronquées; cibles ≥44px; overflow contrôlé — **live** |
| UX-P2-001 | ThemeSync / Tailwind | Tous | P2 | M | Med | Soit tokens `dark:` + toggle i18n, soit suppression ThemeSync + store theme |
| UX-P2-002 | DataTable admin | Staff | P2 | M | Med | Pattern carte/liste &lt; md **ou** colonnes prioritaires; actions ≥44px |
| UX-P2-003 | Home search Input | Visitor | P2 | S | Low | Label visible ou `aria-label` i18n (pas placeholder seul) |
| UX-P2-004 | Modal overlay | Tous | P2 | S | Low | Focus trap + ESC + retour focus (a11y dialog) — vérifier live |
| UX-P2-005 | Sticky Navbar | Tous | P2 | S | Low | `scroll-padding-top` / compensation focus non obscurci (Pro Max) |
| UX-P3-001 | Catch-all `*` | Visitor | P3 | S | Low | Page 404 i18n dédiée au lieu de redirect silencieux |
| UX-P3-002 | Sidebar icons | Staff | P3 | S | Low | `aria-hidden` sur icônes décoratives à côté du texte |

---

## B. Nouvelles features / patterns (nouveaux fichiers)

| ID | Description | Profil | Sévérité | Effort | Risque | Note NON_REGRESSION |
|----|-------------|--------|----------|--------|--------|---------------------|
| UX-NF-001 | Composant `RoleWorkspaceNav` / drawer mobile admin | Staff | P0 | M | Med | Nouveau composant + intégration AdminLayout; ne pas gonfler Sidebar existante sans extraction |
| UX-NF-002 | Composant `FormErrorSummary` réutilisable | Public+ | P1 | M | Low | Nouveau fichier forms/; brancher sur auth puis admin forms |
| UX-NF-003 | Lien / entrée Navbar « Mes alertes » | USER | P1 | S | Low | Préférer extension nav via config links typée, pas hardcode |
| UX-NF-004 | Page `NotFoundPage` | Public | P3 | S | Low | Nouveau page + route avant redirect |
| UX-NF-005 | Design tokens CSS variables layer (optionnel) | Tous | P2 | L | High | Uniquement post-MASTER APPROVED; nouveaux fichiers tokens |

**Hors backlog UX (ne pas confondre):** nouvelles règles métier, API, RBAC, migrations — hors mission.

---

## C. Priorisation proposée (post-approbation)

1. UX-P0-001 + UX-NF-001 (nav mobile staff)  
2. UX-P0-002 + UX-P1-001 (entrée rôle + i18n)  
3. UX-P1-002 + UX-NF-003 (alertes)  
4. UX-P1-003 + UX-NF-002 (a11y forms)  
5. UX-P1-004, UX-P2-*  
6. Décision MASTER → UX-P1-005  

---

## D. Ce qui est déjà correct (ne pas « réparer »)

- Tokens `min-h-touch` / `min-w-touch` sur Button, Input, Select, Navbar menu  
- `FreshnessBadge` + tri freshness  
- `EmptyState` sur listes clés  
- Sidebar filtre `hasMinRole` (desktop)  
- i18n fr/pt sur la majorité des pages admin
