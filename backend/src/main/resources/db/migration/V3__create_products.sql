-- V3__create_products.sql
-- Description: Catalogue des produits alimentaires suivis
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TABLE products (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    name_pt      VARCHAR(255),
    category     VARCHAR(100) NOT NULL,
    default_unit VARCHAR(50)  NOT NULL,
    variants     JSONB        NOT NULL DEFAULT '[]',
    description  TEXT,
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_category ON products (category);
CREATE INDEX idx_products_is_active ON products (is_active);
