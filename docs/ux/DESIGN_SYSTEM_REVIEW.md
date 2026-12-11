# Revue design system — FOOD-PRICE-UX-AUDIT-001

**STATUS: NOT APPROVED**  
Ne pas utiliser `design-system/food-price-monitor/MASTER.md` comme source de vérité d’implémentation.

---

## 1. Sources comparées

| Source | Primary | Secondary | Accent | Mode | Catégorie / style |
|--------|---------|-----------|--------|------|-------------------|
| `.cursorrules` | `#1A5276` | `#2E86C1` | `#27AE60` | Light-first (sémantique vert/rouge prix) | Transparence alimentaire |
| `tailwind.config.ts` (runtime) | `#1A5276` | `#2E86C1` | `#27AE60` | Pas de `darkMode` / pas de `dark:` | **Source runtime actuelle** |
| `MASTER.md` (généré) | `#1E293B` | `#334155` | `#22C55E` | Dark IoT | Smart Home/IoT + Glassmorphism |
| Pro Max design-system query | `#059669` | `#10B981` | `#059669` | Light biophilic | Trust & Authority + Organic Biophilic |
| Pro Max color « civic » | `#1E40AF` | `#3B82F6` | `#16A34A` | Light | Government Portal |

---

## 2. Conflits

1. **MASTER vs runtime:** palette dark slate IoT ≠ Tailwind civic blue déjà câblé.  
2. **MASTER vs .cursorrules:** catégorie produit erronée (IoT ≠ food price transparency).  
3. **Pro Max biophilic green vs .cursorrules blue:** le skill a classé « food/organic » → vert; le produit institutionnel a choisi bleu confiance.  
4. **Typo MASTER / Pro Max:** Fira Code + Fira Sans — non observé dans le frontend (stacks Tailwind utilitaires; pas d’import Fira vérifié dans cet audit).  
5. **ThemeSync:** classe `html.dark` sans tokens dark → feature morte (code-evidence).

---

## 3. Recommandation (à valider humainement)

| Décision | Recommandation | Justification |
|----------|----------------|---------------|
| Palette primaire | **KEEP** `#1A5276` / `#2E86C1` / `#27AE60` | Aligné `.cursorrules` + Tailwind runtime; évite rework massif |
| Accent sémantique prix | **KEEP** vert baisse / rouge hausse / gris stable | Règle métier cursorrules |
| Style global | **CHANGE MASTER** vers Trust & Authority **light**, pas IoT dark | Audience ONG / autorités / ménages |
| Style biophilic Pro Max | **OPTIONAL accents** (rayon 16px, ombres douces) sans remplacer primary | Enrichissement, pas identité |
| Palette civic Pro Max `#1E40AF` | **DO NOT APPLY** sans décision | Proche conceptuellement mais ≠ tokens existants |
| Dark mode | **CHANGE** : soit retirer ThemeSync, soit définir tokens `dark:` complets + toggle i18n | État actuel trompeur |
| Typographie | **KEEP** stack actuelle jusqu’à audit live; éviter Fira Code pour corps grand public | Lisibilité low-bandwidth / mobile |
| Composants | Documenter tokens `min-h-touch` / `min-w-touch` dans futur MASTER | Déjà bons patterns |

---

## 4. Actions sur artefacts

| Artefact | Action proposée |
|----------|-----------------|
| `MASTER.md` | Marquer NOT APPROVED; régénérer après décision (query civic/trust blue + food prices, mode light) — **pas dans cette mission** |
| `pages/price-comparison.md` | Réviser après MASTER approuvé |
| Commit git `design-system/` | Seulement post-approbation (voir Phase H dans `UX_AUDIT.md`) |

---

## 5. Critères pour passer à APPROVED

1. Décision humaine écrite: KEEP palette cursorrules **ou** nouvelle palette documentée.  
2. MASTER régénéré / édité aligné runtime Tailwind.  
3. Mode light/dark explicite (supporté ou retiré).  
4. Tokens spacing / touch / états (loading, empty, error, success) listés.  
5. Validation orchestrateur + stakeholder — **pas l’agent UX seul**.
