-- V18__add_product_image_url.sql
-- Description: Ajoute une URL d'image optionnelle sur le catalogue produits
-- Date: 2026-12-11

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS image_url VARCHAR(500);
