# Guide de déploiement — VPS Ubuntu 24.04

## 1. Préparer le serveur

```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y docker.io docker-compose-plugin git curl
sudo usermod -aG docker $USER
```

Reconnectez-vous pour appliquer le groupe `docker`.

## 2. Cloner le dépôt

```bash
git clone <url-du-repo> food-price-tracker
cd food-price-tracker
```

## 3. Configuration

```bash
cp .env.prod.example .env.prod
nano .env.prod
```

Définir des secrets forts :

- `DB_PASS` — mot de passe PostgreSQL  
- `JWT_SECRET` — chaîne aléatoire ≥ 32 caractères  
- `PARTNER_API_KEY` — clé API partenaire (**env-only**, jamais en dur ni dans git ; obligatoire en profil prod pour `/api/v1/partner/*`)

## 4. Démarrer la stack

Fresh start (volume vide inclus) — **pas de psql / hotfix manuel** :

```bash
docker compose -f docker-compose.prod.yml --env-file .env.prod down -v
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
```

Ordre : `postgres` (healthy) → `flyway-init` (bootstrap V1–V17 + hotfix V16 hors classpath, exit 0) → `backend` → `frontend`.  
Détail du contrat : [FLYWAY.md](./FLYWAY.md).

Sans reset de volume (mise à jour) :

```bash
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
```

Vérifications :

```bash
docker compose -f docker-compose.prod.yml --env-file .env.prod ps
docker compose -f docker-compose.prod.yml --env-file .env.prod logs flyway-init --tail 40
curl -s http://localhost/actuator/health
```

Seul le port **80** est exposé (nginx : SPA + proxy `/api/`).

## 5. Nginx reverse proxy (optionnel, HTTPS)

Installer Certbot et configurer un vhost pointant vers `127.0.0.1:80`, ou terminer TLS sur un nginx hôte :

```nginx
server {
    listen 443 ssl http2;
    server_name prix.example.com;
    ssl_certificate /etc/letsencrypt/live/prix.example.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/prix.example.com/privkey.pem;

    location / {
        proxy_pass http://127.0.0.1:80;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

## 6. Sauvegarde PostgreSQL (cron)

```bash
sudo crontab -e
```

```
0 2 * * * docker exec fpt-postgres-prod pg_dump -U foodprice foodprice | gzip > /var/backups/foodprice_$(date +\%F).sql.gz
```

Conserver 7 à 30 jours de backups hors du serveur.

## 7. Mises à jour

```bash
git pull
docker compose -f docker-compose.prod.yml --env-file .env.prod build
docker compose -f docker-compose.prod.yml --env-file .env.prod up -d
```

## 8. CI

GitHub Actions (`.github/workflows/ci.yml`) : sur push/PR vers `main` —

| Job | Contenu |
|-----|---------|
| **backend** | `./mvnw -B test` (JDK 21) |
| **frontend** | `npm ci` / `npm test` / `npm run build` (Node 20) |
| **flyway-gate** | Postgres 16 + `scripts/flyway-bootstrap.sh` (fresh V1–V17, hotfix hors classpath) |

Aucun secret requis pour la CI (credentials gate = defaults `foodprice` / `foodprice_dev`). Détail : [FLYWAY.md § CI](./FLYWAY.md#procédure--ci).
## Dépannage

| Symptôme | Action |
|----------|--------|
| `flyway-init` exit ≠ 0 | `docker logs fpt-flyway-init-prod` — gate V1–V17 ; voir [FLYWAY.md](./FLYWAY.md) |
| Backend unhealthy | `docker logs fpt-backend-prod` — démarrer seulement **après** `flyway-init` OK ; attendre health (~2 min) |
| 502 sur /api | Vérifier que `fpt-backend-prod` est healthy |
| PWA ne s'installe pas | HTTPS requis en production (localhost OK en dev) |
| Rollback stack | `docker compose -f docker-compose.prod.yml --env-file .env.prod down` ; restaurer un `pg_dump` si besoin, puis `up -d --build` |
