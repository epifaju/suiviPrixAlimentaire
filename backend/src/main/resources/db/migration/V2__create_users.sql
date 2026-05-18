-- V2__create_users.sql
-- Description: Types ENUM user_role et table utilisateurs
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TYPE user_role AS ENUM (
    'VISITOR',
    'USER',
    'COLLECTOR',
    'VALIDATOR',
    'ANALYST',
    'ADMIN'
);

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255),
    role          user_role    NOT NULL DEFAULT 'USER',
    phone         VARCHAR(50),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    last_login    TIMESTAMPTZ,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users (email);
