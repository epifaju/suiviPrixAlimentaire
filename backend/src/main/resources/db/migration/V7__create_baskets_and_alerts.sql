-- V7__create_baskets_and_alerts.sql
-- Description: Paniers utilisateurs, alertes prix et notifications
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TABLE baskets (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id),
    name       VARCHAR(255) NOT NULL,
    items      JSONB        NOT NULL DEFAULT '[]',
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_baskets_user_id ON baskets (user_id);

CREATE TYPE threshold_type AS ENUM (
    'ABOVE',
    'BELOW',
    'VARIATION_PCT'
);

CREATE TABLE alerts (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT          NOT NULL REFERENCES users (id),
    product_id      BIGINT          NOT NULL REFERENCES products (id),
    market_id       BIGINT REFERENCES markets (id),
    city_id         BIGINT REFERENCES cities (id),
    threshold_type  threshold_type  NOT NULL,
    threshold_value DECIMAL(12, 2)  NOT NULL,
    channel         VARCHAR(50)     NOT NULL DEFAULT 'PUSH',
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    last_triggered  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_alerts_user_active ON alerts (user_id, is_active);

CREATE TABLE alert_notifications (
    id           BIGSERIAL PRIMARY KEY,
    alert_id     BIGINT         NOT NULL REFERENCES alerts (id),
    triggered_at TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    price_value  DECIMAL(12, 2),
    channel      VARCHAR(50),
    is_sent      BOOLEAN        NOT NULL DEFAULT FALSE
);
