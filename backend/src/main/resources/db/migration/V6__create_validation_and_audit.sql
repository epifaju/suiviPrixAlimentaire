-- V6__create_validation_and_audit.sql
-- Description: Historique des validations et journal d'audit
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TABLE price_validations (
    id              BIGSERIAL PRIMARY KEY,
    entry_id        BIGINT         NOT NULL REFERENCES price_entries (id),
    validator_id    BIGINT         NOT NULL REFERENCES users (id),
    action          VARCHAR(50)    NOT NULL,
    note            TEXT,
    original_price  DECIMAL(12, 2),
    corrected_price DECIMAL(12, 2),
    validated_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE audit_logs (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT REFERENCES users (id),
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id   BIGINT,
    payload     JSONB,
    ip_address  VARCHAR(45),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_user_created_at
    ON audit_logs (user_id, created_at DESC);

CREATE INDEX idx_audit_logs_entity_type
    ON audit_logs (entity_type);
