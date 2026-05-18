-- V1__create_cities.sql
-- Description: Table des villes couvertes par l'application
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16

CREATE TABLE cities (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    region       VARCHAR(255),
    country_code CHAR(3)      NOT NULL,
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
