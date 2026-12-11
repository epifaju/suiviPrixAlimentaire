# Stratégie de tests UX — FOOD-PRICE-UX-AUDIT-001

**Destinataire:** agent `tester` (post-implémentation frontend).  
**Contexte:** Phase C PARTIAL LIVE (inspection manuelle navigateur). Les tests automatisés ci-dessous n’ont **pas** été exécutés dans cette mission.

---

## 1. Objectifs

| Objectif | Couverture |
|----------|------------|
| Non-régression fonctionnelle | Parcours prix / auth / admin existants |
| Critères AC | `UX_ACCEPTANCE_CRITERIA.md` |
| A11y WCAG 2.2 AA cible | Forms, focus, labels, contraste (live) |
| Responsive | 360 / 768 / 1024 |
| i18n | fr + pt sur surfaces touchées |

---

## 2. Pyramide recommandée

| Couche | Outil | Quand |
|--------|-------|-------|
| Unit / component | Vitest + Testing Library | `FormErrorSummary`, nav rôle, Profile alerts link |
| Integration hooks | MSW | Mutations auth erreurs |
| E2E smoke | Playwright | Par rôle: visitor, user, collector, validator, admin |
| A11y | Playwright + axe-core (si déjà en stack) ou revue manuelle | Modals, forms, sticky nav |
| Visuel | Screenshots Playwright baselines **après** MASTER APPROVED | Évite flaky avant design figé |

---

## 3. Cas E2E prioritaires (liés backlog)

| ID test | Lié | Scénario |
|---------|-----|----------|
| E2E-UX-01 | UX-P0-001 | Viewport 375px, login COLLECTOR → ouvrir menu → saisie |
| E2E-UX-02 | UX-P0-002 | Login VALIDATOR → entrée workspace → `/admin/validations` |
| E2E-UX-03 | UX-P1-001 | Locale fr puis pt: libellé Admin/workspace traduit |
| E2E-UX-04 | UX-P1-002 | `/profil` → lien Alertes → `/alertes` charge liste |
| E2E-UX-05 | UX-P1-003 | Login mauvais mdp → focus résumé / alerte accessibles |
| E2E-UX-06 | UX-P1-004 | Ouvrir modal admin → bouton close nommé (pas "close" EN) |
| E2E-UX-07 | AC-G6 | `/prix/:id` affiche badge fraîcheur ou date |
| E2E-UX-08 | RBAC | USER ne voit pas entrée admin; ADMIN la voit |

Réutiliser / étendre: `frontend/e2e/admin-product-image-smoke.spec.ts` comme modèle smoke.

---

## 4. Checks manuels obligatoires (live)

À faire une fois stack UP (5173 + API):

1. Contraste hero home (`text-white/80` sur dégradé).  
2. Overflow tables admin 360px + actions.  
3. Sticky navbar + focus clavier (Tab) — focus non entièrement masqué.  
4. Theme: basculer dark si UI existe; sinon confirmer absence de classe orpheline.  
5. Reduced motion OS.

---

## 5. Hors scope tester UX

- Tests sécurité JWT / upload (→ security-auditor)  
- Contrats API / Flyway (→ backend / database)  
- Approbation MASTER (→ humain + orchestrator)

---

## 6. Definition of Done UX sprint

- [ ] AC liés au sprint cochés  
- [ ] E2E-UX correspondants verts en fr **et** pt  
- [ ] Aucune régression smoke admin / public  
- [ ] Revue `ux-ui-designer` conformité design **approuvé**  
- [ ] `verifier` avec preuves (logs / rapports tests)
