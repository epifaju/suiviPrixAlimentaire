-- V17__phase2_community_stock_partner.sql
-- Phase 2 : contributions communautaires, ruptures de stock, clés API partenaires

CREATE TYPE entry_source AS ENUM ('COLLECTOR', 'COMMUNITY');

ALTER TABLE price_entries
    ADD COLUMN IF NOT EXISTS source entry_source NOT NULL DEFAULT 'COLLECTOR';

CREATE TYPE shortage_status AS ENUM ('REPORTED', 'CONFIRMED', 'DISMISSED');

CREATE TABLE stock_shortage_reports (
    id           BIGSERIAL PRIMARY KEY,
    product_id   BIGINT          NOT NULL REFERENCES products (id),
    market_id    BIGINT          NOT NULL REFERENCES markets (id),
    reporter_id  BIGINT          REFERENCES users (id),
    status       shortage_status NOT NULL DEFAULT 'REPORTED',
    comment      TEXT,
    reported_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    reviewed_at  TIMESTAMPTZ,
    reviewed_by  BIGINT          REFERENCES users (id)
);

CREATE INDEX idx_stock_shortage_market_status ON stock_shortage_reports (market_id, status);
CREATE INDEX idx_stock_shortage_product ON stock_shortage_reports (product_id, reported_at DESC);

CREATE TABLE partner_api_clients (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(200)  NOT NULL,
    api_key_hash  VARCHAR(100)  NOT NULL,
    is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Clés API : configurer app.partner.api-keys (voir docs/PHASE2.md) ou insérer via admin.
