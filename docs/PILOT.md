# Guide pilote — Guinée-Bissau

Ce document accompagne le **déploiement pilote** (priorité 2) avant la Phase 2 du PRD.

## 1. Démarrer l'environnement

### Développement (Docker)

Fresh (volume vide) — bootstrap Flyway automatisé via `flyway-init` (voir [FLYWAY.md](./FLYWAY.md)) :

```bash
docker compose down -v
docker compose up -d --build
```

Sans reset de volume :

```bash
docker compose up -d --build
```

| Service | URL |
|---------|-----|
| Application | http://localhost:15174 |
| API | http://localhost:8082 |
| Swagger | http://localhost:8082/swagger-ui.html |
| Adminer (BDD) | http://localhost:8081 |

Preuve santé : `curl -s http://localhost:8082/actuator/health` et `docker compose logs flyway-init --tail 20`.

### Production (VPS)

Voir [DEPLOYMENT.md](./DEPLOYMENT.md) et `docker-compose.prod.yml`.

## 2. Comptes et rôles pilote

Mot de passe de test : **`Password123!`**

| Email | Rôle | Usage pilote |
|-------|------|----------------|
| `admin@foodprice.local` | ADMIN | Produits, marchés, **règles**, utilisateurs |
| `collector@foodprice.local` | COLLECTOR | Saisie terrain `/collecteur/saisie` |
| `validator@foodprice.local` | VALIDATOR | Validation `/admin/validations` |

Créer des comptes réels via **Admin → Utilisateurs** avant le terrain.

## 3. Périmètre géographique

- **Ville pilote** : Bissau (`GNB`)
- **Marchés** : Bandim, Pentenchu, Ajuda, Luanda, 17 de Setembro, Bra, Port, Supermercado Centro
- **Produits** : 15 produits essentiels (riz, huile, lait, etc.)

La migration **V16** ajoute : règles MIN_MAX sur riz/lait/huile, affectations collecteur sur 3 marchés, historique 30 j sur riz/lait (Bandim).  
Sur base vide, le service Compose `flyway-init` applique le contournement ops (hotfix hors classpath) avant le démarrage du backend — aucun `psql` manuel pour un fresh start.

## 4. Protocole de collecte quotidienne

1. **Matin** : le collecteur ouvre l'app (PWA), se connecte, choisit **Bissau** dans la barre du haut.
2. Sur **Saisie collecteur**, sélectionner le marché du jour (marché assigné).
3. Saisir **prix + unité** pour chaque produit de la liste cible (minimum 10 produits / marché).
4. **Validateur** : traiter les relevés `PENDING` avant 18h (approuver / rejeter / corriger).
5. **Admin** : vérifier le dashboard et les anomalies.

### Liste produits prioritaires (pilote)

Riz, Huile de cuisine, Tomate, Oignon, Farine, Lait, Pain, Poulet, Poisson, Haricots.

## 5. Vérifications hebdomadaires

- [ ] Prix du jour visibles sur `/produits` et comparaison `/prix/{id}`
- [ ] Graphique 30 j sur `/historique/{productId}/{marketId}`
- [ ] Panier `/panier` : comparaison sur ≥ 3 marchés
- [ ] Au moins 1 alerte utilisateur testée
- [ ] Export CSV admin fonctionnel
- [ ] Journal d'audit : actions CREATE sur `validation_rules`

## 6. Indicateurs pilote (4 semaines)

| Indicateur | Objectif |
|------------|----------|
| Relevés / jour | ≥ 20 |
| Taux validation | ≥ 80 % |
| Marchés actifs | ≥ 3 |
| WAU (utilisateurs) | ≥ 10 |

## 7. Passage Phase 2

Une fois le pilote stable (4 semaines, critères ci-dessus) :

1. Contribution communautaire contrôlée
2. Signalement ruptures de stock
3. API partenaires institutionnels
4. Tableaux de bord institutionnels avancés

Voir le PRD §4.2 et §11 (Phase 2).
