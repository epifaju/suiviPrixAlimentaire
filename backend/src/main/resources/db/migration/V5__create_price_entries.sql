-- V5__create_price_entries.sql
-- Description: Relevés de prix (table principale)
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TYPE entry_status AS ENUM (
    'DRAFT',
    'PENDING',
    'APPROVED',
    'REJECTED',
    'CORRECTED'
);

CREATE TABLE price_entries (
    id               BIGSERIAL PRIMARY KEY,
    product_id       BIGINT         NOT NULL REFERENCES products (id),
    market_id        BIGINT         NOT NULL REFERENCES markets (id),
    collector_id     BIGINT         NOT NULL REFERENCES users (id),
    price            DECIMAL(12, 2) NOT NULL CHECK (price > 0),
    unit             VARCHAR(50)    NOT NULL,
    price_date       DATE           NOT NULL,
    status           entry_status   NOT NULL DEFAULT 'PENDING',
    confidence_score DECIMAL(3, 2)  NOT NULL DEFAULT 1.0,
    photo_url        VARCHAR(500),
    comment          TEXT,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_price_entries_product_market_collector_date
        UNIQUE (product_id, market_id, collector_id, price_date)
);

CREATE INDEX idx_price_entries_product_market_date
    ON price_entries (product_id, market_id, price_date DESC);

CREATE INDEX idx_price_entries_status_date
    ON price_entries (status, price_date);

CREATE INDEX idx_price_entries_collector_date
    ON price_entries (collector_id, price_date);
