-- V8__create_validation_rules_and_assignments.sql
-- Description: Règles de validation, assignations collecteurs et abonnements push
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TABLE validation_rules (
    id            BIGSERIAL PRIMARY KEY,
    product_id    BIGINT REFERENCES products (id),
    rule_type     VARCHAR(100)   NOT NULL,
    threshold_pct DECIMAL(5, 2)  NOT NULL DEFAULT 50.0,
    min_price     DECIMAL(12, 2),
    max_price     DECIMAL(12, 2),
    description   TEXT,
    is_active     BOOLEAN        NOT NULL DEFAULT TRUE,
    created_by    BIGINT REFERENCES users (id),
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE collector_assignments (
    id           BIGSERIAL PRIMARY KEY,
    collector_id BIGINT      NOT NULL REFERENCES users (id),
    market_id    BIGINT      NOT NULL REFERENCES markets (id),
    assigned_by  BIGINT REFERENCES users (id),
    start_date   DATE        NOT NULL,
    end_date     DATE,
    is_active    BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_collector_assignments_collector_active
    ON collector_assignments (collector_id, is_active);

CREATE TABLE push_subscriptions (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id),
    endpoint   TEXT         NOT NULL UNIQUE,
    p256dh_key TEXT,
    auth_key   TEXT,
    user_agent VARCHAR(500),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
