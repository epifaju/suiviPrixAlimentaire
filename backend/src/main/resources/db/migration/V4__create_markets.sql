-- V4__create_markets.sql
-- Description: Types ENUM market_type et référentiel des marchés
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TYPE market_type AS ENUM (
    'DAILY',
    'WEEKLY',
    'WHOLESALE',
    'SUPERMARKET',
    'OTHER'
);

CREATE TABLE markets (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    city_id     BIGINT       NOT NULL REFERENCES cities (id),
    address     TEXT,
    lat         DECIMAL(9, 6),
    lng         DECIMAL(9, 6),
    market_type market_type  NOT NULL DEFAULT 'DAILY',
    schedule    JSONB        NOT NULL DEFAULT '{}',
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_markets_city_id ON markets (city_id);
CREATE INDEX idx_markets_is_active ON markets (is_active);
