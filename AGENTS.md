# Équipe multi-agents — food-price-tracker

Configuration Cursor : sous-agents dans [`.cursor/agents/`](.cursor/agents/), règles dans [`.cursor/rules/`](.cursor/rules/), standards dans [`.cursorrules`](.cursorrules).

## Agents

| Agent | Rôle | Invocation |
|-------|------|------------|
| **orchestrator** | Planifie, découpe, délègue, synthétise | `/orchestrator` |
| **backend-developer** | Java 21 / Spring Boot / API | `/backend-developer` |
| **frontend-developer** | React / TS / i18n / PWA | `/frontend-developer` |
| **ux-ui-designer** | Audit UX/UI, design system, parcours | `/ux-ui-designer` |
| **database-architect** | PostgreSQL / Flyway (migrations immuables) | `/database-architect` |
| **tester** | JUnit, Vitest, Playwright | `/tester` |
| **reviewer** | Revue conformité & qualité (lecture seule) | `/reviewer` |
| **security-auditor** | JWT, RBAC, secrets, uploads (lecture seule) | `/security-auditor` |
| **devops-engineer** | Docker, Nginx, env, CI | `/devops-engineer` |
| **debugger** | Analyse de cause racine | `/debugger` |
| **verifier** | Preuve que le livrable fonctionne | `/verifier` |

## Comment utiliser

```text
/orchestrator Ajoute un export mensuel des prix par région pour le rôle ANALYST
```

```text
/backend-developer Implémente GET /api/v1/admin/exports/monthly selon le plan
/frontend-developer Ajoute la page admin d'export (i18n fr+pt)
/tester Couvre le service d'export + un E2E admin
/reviewer Revue le diff export mensuel
/verifier Confirme les critères d'acceptation
```

L'agent principal peut aussi déléguer automatiquement selon les `description` des fichiers `.cursor/agents/*.md`.

## Pipeline recommandé

```
demande → orchestrator → [ux-ui-designer?] → [database-architect?]
                      → backend-developer ↘ frontend-developer → tester
                      → security-auditor? → reviewer → verifier
```

Refonte UX significative : voir pipeline dans `.cursor/rules/multi-agent-workflow.mdc`
(audit → validation humaine → frontend → tests a11y/responsive → review).

## Plugins / skills (coordination)

- **Superpowers** : méthode (plan, TDD, verify) — ne remplace pas l'orchestrateur.
- **Ponytail** : plus petite modification correcte — sans supprimer sécurité / tests / i18n.
- **UI UX Pro Max** : via `ux-ui-designer` (référent) ; frontend après design approuvé.

## Non négociables (rappel)

- Nouvelles features → **nouveaux fichiers** (pas de greffe sur l'existant sauf bugfix)
- Migrations Flyway → **jamais** réécrites
- API → DTO + `@PreAuthorize` + pagination
- UI → TypeScript strict + i18n `fr`/`pt` + mobile-first
