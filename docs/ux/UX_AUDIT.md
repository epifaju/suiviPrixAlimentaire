# UX Audit — FOOD-PRICE-UX-AUDIT-001

**Mission:** FOOD-PRICE-UX-AUDIT-001  
**Date:** 2026-12-11  
**Agent:** ux-ui-designer  
**Statut Phase C (visuelle):** PARTIAL LIVE — Docker `http://localhost:15174` + API `:8082` UP; Vite `:5173` DOWN (non requis)  
**Portée:** Audit UX/UI + inventaire + design system review + backlog. **Aucune implémentation.**

---

## 1. Synthèse exécutive

L’application dispose d’une base mobile-first utile (tokens `min-h-touch`, `FreshnessBadge`, `EmptyState`, i18n fr/pt sur la plupart des surfaces). Les écarts critiques portent sur **l’accès aux espaces métier selon le rôle**, **l’IA admin mobile absente**, **des messages produit obsolètes** (alertes « bientôt » alors que `/alertes` existe), et un **design system MASTER non aligné** (IoT sombre vs `.cursorrules` / Tailwind réel).

**Verdict:** prêt pour un plan de redesign ciblé après validation humaine du design system. Ne pas implémenter tant que `MASTER.md` n’est pas approuvé (statut actuel: **NOT APPROVED**).

---

## 2. Méthode

| Phase | Action | Résultat |
|-------|--------|----------|
| A | Lecture skill UI UX Pro Max + recherches | Voir §3 |
| B | Inventaire routes (`Step10App.tsx`) + composants layout/forms | `SCREEN_INVENTORY.md`, `USER_JOURNEYS.md` |
| C | Inspection UI live | **PARTIAL** — navigateur Cursor sur `:15174` (viewports 360/390/768/1440) |
| D | Revue design system | `DESIGN_SYSTEM_REVIEW.md` |
| E | Backlog + AC + stratégie tests | fichiers dédiés |
| H | Stratégie git untracked | §8 |

**Distinction des preuves**

| Type | Signification |
|------|----------------|
| **code-evidence** | Observation dans le source (fichiers cités) |
| **live visual** | Capture / parcours navigateur sur Docker `:15174` (voir §4.1) |
| **assumption** | Hypothèse non vérifiée en live — marquée explicitement |

---

## 3. UI UX Pro Max — preuves

Skill lu: `.cursor/skills/ui-ux-pro-max/SKILL.md`.

### 3.1 Commandes exécutées (orchestrateur + audit)

```text
python .cursor/skills/ui-ux-pro-max/scripts/search.py "food price market transparency mobile low-bandwidth" --design-system -p "Food Price Tracker"
python .cursor/skills/ui-ux-pro-max/scripts/search.py "mobile first touch targets data freshness" --domain ux
python .cursor/skills/ui-ux-pro-max/scripts/search.py "error summary validation" --domain ux
python .cursor/skills/ui-ux-pro-max/scripts/search.py "table filter performance" --stack react
python .cursor/skills/ui-ux-pro-max/scripts/search.py "price comparison trend chart" --domain chart
python .cursor/skills/ui-ux-pro-max/scripts/search.py "government civic trust blue" --domain color
python .cursor/skills/ui-ux-pro-max/scripts/search.py "focus not obscured sticky nav" --domain ux
python .cursor/skills/ui-ux-pro-max/scripts/search.py "accessible form labels" --domain ux
python .cursor/skills/ui-ux-pro-max/scripts/search.py "empty state loading skeleton" --domain ux
```

Note: `--stack react "responsive table filters charts"` → 0 matches; retry `"table filter performance"` → OK.

### 3.2 Résultats retenus (adaptés au produit)

| Source | Recommandation | Adaptation projet |
|--------|----------------|-------------------|
| Design-system | Pattern Trust & Authority; Style Organic Biophilic; Primary `#059669` | **Conflit** avec `.cursorrules` `#1A5276` et MASTER IoT `#1E293B` — ne pas appliquer sans décision humaine |
| Color civic | Government Portal: Primary `#1E40AF`, Accent `#16A34A` | Plus proche de la direction « transparence civile »; proche mais ≠ cursorrules |
| UX touch | Touch target size/spacing **HIGH** | Aligné avec tokens `min-h-touch` déjà présents |
| UX forms | Focusable error summary **HIGH** | Login/Signup: erreurs surtout via toast (code-evidence) |
| Chart | Line pour tendances prix; Bar pour comparaison marchés | Cohérent avec Recharts existant |
| React stack | Debounce filtres; virtualiser listes longues | Pertinent admin / catalogue |

### 3.3 Anti-patterns Pro Max à éviter ici

- Greenwashing / absence de données réelles  
- Toast-only errors sans résumé focusable  
- Cibles tactiles < 44px sans zone étendue  
- Distinction série de graphiques par hue seule  

---

## 4. Fichiers / écrans inspectés (code)

| Zone | Fichiers |
|------|----------|
| Routes | `frontend/src/Step10App.tsx` |
| Nav / admin shell | `Navbar.tsx`, `SidebarStep10.tsx`, `AdminLayoutStep10.tsx` |
| Thème | `main.tsx` (`ThemeSync`), `uiStore.ts`, `tailwind.config.ts` |
| Profil / alertes | `ProfilePage.tsx`, `AlertsPage.tsx` → `AlertsPageContent` |
| Prix / fraîcheur | `PriceComparisonPage.tsx`, `FreshnessBadge.tsx` |
| Auth | `LoginPage.tsx`, `SignupPage.tsx` |
| UI kit | `Button.tsx`, `Modal.tsx`, `DataTable.tsx`, `EmptyState.tsx` |
| Design system | `design-system/food-price-monitor/MASTER.md` |
| Règles | `.cursorrules` (palette, i18n, mobile-first) |

### 4.1 Interfaces réellement inspectées (live visual)

Base URL: `http://localhost:15174` · Comptes test README (`Password123!`).

| Viewport | Pages / rôles | Constats live |
|----------|---------------|---------------|
| **360** | `/`, `/produits`, `/collecteur/saisie` (COLLECTOR) | Header dense; bouton « Se connecter » / actions tronqués; catalogue OK; saisie **sans sidebar**; labels bruts `auth.collector_date` / `auth.collector_comment` |
| **390** | `/prix/1`, `/admin/dashboard` (ADMIN) | Comparaison Riz + graphique; « Se déconnecter » tronqué (« déc… »); bouton **« Admin »** visible/tronqué; KPI dashboard OK; **pas de sidebar staff** |
| **768** | `/collecteur/saisie` (COLLECTOR) | Sidebar « Administration » visible; entrée « Saisie des prix »; mêmes clés i18n brutes |
| **1440** | `/admin/dashboard` (session ADMIN) | Emulation appliquée; sidebar attendue (md+) — capture non re-photographiée après clear metrics |

**États observés live:** loading (spinners home/catalogue avant hydrate) · normal (catalogue + prix) · données partielles (`— / kg` Haricots) · auth OK (collector/admin).  
**Non inspectés live:** VALIDATOR queue, ANALYST export, USER `/alertes`/`/profil`, `/403` forcé, empty/error submit collecteur, 1024/1920 screenshots dédiés, contrastes WCAG mesurés (outil).

---

## 5. Findings résumé (détail IDs → backlog)

### P0 — bloquant parcours

| ID | Problème | Preuve |
|----|----------|--------|
| UX-P0-001 | Sidebar admin `hidden md:block` — **pas de navigation admin/collecteur sur mobile** | code + **live** 360/390 (`/collecteur/saisie`, `/admin/dashboard`) |
| UX-P0-002 | Entrée métier absente pour COLLECTOR / VALIDATOR / ANALYST depuis la Navbar publique (bouton « Admin » réservé ADMIN) | `Navbar.tsx` + **live** collector sans lien métier hors URL |

### P1 — haute priorité

| ID | Problème | Preuve |
|----|----------|--------|
| UX-P1-001 | Texte « Admin » hardcodé (violation i18n) | code + **live** bouton « Admin » / « Admi… » |
| UX-P1-002 | Profil affiche `alerts_coming_soon` alors que `/alertes` existe | `ProfilePage.tsx` (code; non rejoué live) |
| UX-P1-003 | Erreurs auth / formulaires: toast sans résumé d’erreurs focusable | Login/Signup + Pro Max (code; échec login non forcé live) |
| UX-P1-004 | Modal: `aria-label="close"` / `"close overlay"` non i18n | `Modal.tsx` |
| UX-P1-005 | MASTER.md catégorie Smart Home/IoT + palette dark — **non approuvé**, diverge du runtime | `MASTER.md` vs `tailwind.config.ts` |
| UX-P1-006 | Clés i18n brutes sur saisie collecteur | **live** `auth.collector_date`, `auth.collector_comment` |
| UX-P1-007 | Overflow header mobile (login / logout / Admin tronqués) | **live** 360–390 |

### P2 / P3 — voir `UX_IMPLEMENTATION_BACKLOG.md`

Dont: `ThemeSync` sans classes `dark:` ni toggle UI; DataTable scroll-only mobile; home search placeholder-dominant; CTA « Rechercher » sur fond hero bleu (contraste à mesurer).

---

## 6. Ponytail vs NON_REGRESSION

**Ponytail** = plus petite modification correcte.  
**NON_REGRESSION (.cursorrules)** = pour une *nouvelle* fonctionnalité, créer de **nouveaux fichiers** (composants, pages, services), ne pas greffer dans l’existant sauf bugfix.

Conséquence pour le backlog UX:

- Correctifs de bugs UX (i18n manquant, lien mort, label) → modification ciblée de fichiers existants OK.  
- Nouvelles patterns (nav rôle, mobile admin drawer, error summary réutilisable) → **nouveaux composants / fichiers**, pas fusion dans `Navbar.tsx` / pages existantes « pour simplifier ».

---

## 7. Risques & dépendances

| Risque | Impact |
|--------|--------|
| Implémenter avant approbation MASTER | Divergence visuelle / rework |
| Appliquer Primary Pro Max `#059669` sans arbitrage | Cassure identité `#1A5276` déjà en prod code |
| Refonte globale sans isolation worktree | Conflits multi-agents |
| Contrastes WCAG non instrumentés | Ratios 4.5:1 non prouvés (surtout CTA hero) |
| Viewports 1024/1920 peu documentés en capture | Risque de faux négatif desktop large |

**Dépendances:** décision humaine design system; agent frontend après approbation; tester selon `UX_TEST_STRATEGY.md`.

---

## 8. Phase H — stratégie git (proposition, sans git ops)

État observé: `?? .cursor/skills/` et `?? design-system/` (untracked).

| Artefact | Proposition | Raison |
|----------|-------------|--------|
| `.cursor/skills/ui-ux-pro-max/` (+ autres skills projet) | **Committer** dans le repo (ou submodule documenté) | Reproductibilité des audits; scripts Pro Max versionnés avec le monorepo |
| `design-system/food-price-monitor/` | **Committer après approbation MASTER** uniquement | Aujourd’hui NOT APPROVED — éviter de figer une vérité IoT dark |
| `docs/ux/*` | **Committer** avec la mission d’audit | Livrables stakeholders |
| Skills personnels hors repo (`~/.cursor/skills`) | Ne pas copier en masse | Hors périmètre produit |

Alternatives si le repo doit rester léger:

1. Ajouter `.cursor/skills/` au tracking sélectif (exclure `**/node_modules` / caches).  
2. Documenter dans README: « installer Pro Max via skill copy » — **moins recommandé** (dérive de versions).  
3. Ne pas committer `MASTER.md` tant que statut ≠ APPROVED; garder un stub `STATUS.md` = NOT APPROVED.

**Aucune opération git exécutée dans cette mission.**

---

## 9. Livrables produits

| Fichier | Rôle |
|---------|------|
| `docs/ux/UX_AUDIT.md` | Ce document |
| `docs/ux/SCREEN_INVENTORY.md` | Routes / pages |
| `docs/ux/USER_JOURNEYS.md` | Parcours par profil |
| `docs/ux/DESIGN_SYSTEM_REVIEW.md` | MASTER vs règles vs Tailwind vs Pro Max |
| `docs/ux/UX_IMPLEMENTATION_BACKLOG.md` | Issues P0–P3 |
| `docs/ux/UX_ACCEPTANCE_CRITERIA.md` | Critères redesign futurs |
| `docs/ux/UX_TEST_STRATEGY.md` | Couverture tester |

**Approbation requise:** design system + périmètre redesign — **pas encore demandée ici** (audit only).
