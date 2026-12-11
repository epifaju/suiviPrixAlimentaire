# Hors scope (P4 / Phase 3)

Document de référence pour les sujets **volontairement exclus** du périmètre actuel.
Aucun SDK ni endpoint associés ne doivent être introduits sans décision produit explicite.

## SMS / USSD — HORS SCOPE

| Élément | Statut |
|---------|--------|
| SDK SMS (Twilio, Africa's Talking, etc.) | **Non** — aucun package, aucune config |
| Endpoint `/api/v1/sms` (ou équivalent) | **Non** — ne pas créer |
| Gateway USSD | **Non** — hors stack web/PWA |
| Alertes / consultation prix par SMS | **Reporté** Phase 3 (PRD §11) |

**Raison** : le canal principal est la **PWA** (web + installable) ; SMS/USSD cible les feature phones et impose opérateurs, coûts et conformité réglementaire hors MVP / Phase 2.

**TODO Phase 3 (si adoption)** :

1. Choisir un fournisseur SMS/USSD régional et un modèle de coûts
2. Concevoir l’auth (PIN / numéro) et le rate limiting dédié
3. Ajouter endpoints + audit séparés (pas de greffe sur `/partner` ni `/alerts` existants)
4. Documenter le contrat dans `docs/API.md` avant toute implémentation

Voir aussi : [PHASE2.md](./PHASE2.md) (hors SMS/USSD), [MOBILE.md](./MOBILE.md) (Capacitor / PWA).

## API partenaire — rappel (env-only, table non branchée)

Déjà livré en Phase 2, rappel pour éviter toute dérive :

| Élément | Statut actuel |
|---------|----------------|
| Auth `/api/v1/partner/*` | **Env-only** — `PARTNER_API_KEY` et/ou `APP_PARTNER_API_KEYS_*` |
| Clés dans le code / git | **Interdit** |
| Table `partner_api_clients` (Flyway V17) | Schéma présent, **non branchée** — pas d’auth DB |
| Rotation / multi-clients en BDD | **Reporté** — brancher la table = feature dédiée + migration + audit |

Détails opérationnels : [PHASE2.md § Clé API partenaire](./PHASE2.md#clé-api-partenaire-env-only), [DEPLOYMENT.md](./DEPLOYMENT.md).

## Publication stores (App Store / Play Store)

**Hors scope P4.** Le scaffold Capacitor (voir [MOBILE.md](./MOBILE.md)) permet un wrap natif local ; **aucune** soumission store, signing CI, ni assets marketing n’est prévue ici.
