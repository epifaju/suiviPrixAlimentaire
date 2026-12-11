-- ============================================================
-- Fichier : scripts/flyway-v16-hotfix.sql
-- Rôle    : Contournement ops après échec Flyway V16 (from-scratch)
-- Voir    : docs/FLYWAY.md (contrat bootstrap)
-- Date    : 2026-03-11
-- ============================================================
-- Ne remplace PAS V16 (immuable). Hors classpath:db/migration.
-- Prérequis : V15 success=true ; V16 failed ou absente.
-- Ensuite  : flyway repair && flyway migrate → V17.
-- Idempotent : rejouable sans effet de bord si V16 déjà soldée.
-- ============================================================

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_schema = 'public'
          AND table_name = 'flyway_schema_history'
    ) THEN
        RAISE EXCEPTION 'flyway_schema_history absent — lancer migrate avant ce hotfix';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM flyway_schema_history
        WHERE version = '15' AND success = TRUE
    ) THEN
        RAISE EXCEPTION 'V15 non appliquée — hotfix V16 refusé (prérequis manquant)';
    END IF;

    IF EXISTS (
        SELECT 1 FROM flyway_schema_history
        WHERE version = '16' AND success = TRUE
    ) THEN
        RAISE NOTICE 'V16 déjà success=true — DML pilote éventuellement rejoué (ON CONFLICT / NOT EXISTS), historique Flyway inchangé';
    END IF;
END $$;

BEGIN;

-- Sérialise les runs concurrent (bootstrap Compose / CI / ops manuel)
SELECT pg_advisory_xact_lock(hashtext('foodprice.flyway.v16.hotfix'));

-- --- Règles de validation (idempotent, même logique que V16) ---
INSERT INTO validation_rules (product_id, rule_type, threshold_pct, min_price, max_price, description, created_by, is_active)
SELECT p.id, 'MIN_MAX', 50.00, v.min_p, v.max_p, v.descr, u.id, TRUE
FROM (VALUES
    ('Riz', 400.00, 1200.00, 'Plage pilote riz (XOF/kg) — Bissau'),
    ('Lait', 800.00, 1800.00, 'Plage pilote lait UHT (XOF/L) — Bissau'),
    ('Huile de cuisine', 1000.00, 2200.00, 'Plage pilote huile (XOF/L) — Bissau')
) AS v(product_name, min_p, max_p, descr)
JOIN products p ON p.name = v.product_name
CROSS JOIN users u
WHERE u.email = 'admin@foodprice.local'
  AND NOT EXISTS (
      SELECT 1 FROM validation_rules vr
      WHERE vr.product_id = p.id AND vr.rule_type = 'MIN_MAX' AND vr.is_active = TRUE
  );

-- --- Affectations collecteur (idempotent) ---
INSERT INTO collector_assignments (collector_id, market_id, assigned_by, start_date, end_date, is_active)
SELECT col.id, m.id, adm.id, CURRENT_DATE - INTERVAL '7 days', NULL, TRUE
FROM users col
CROSS JOIN users adm
JOIN markets m ON m.name IN (
    'Mercado de Pentenchu',
    'Supermercado Bissau Centro',
    'Mercado 17 de Setembro'
)
JOIN cities c ON c.id = m.city_id AND c.name = 'Bissau' AND c.country_code = 'GNB'
WHERE col.email = 'collector@foodprice.local'
  AND adm.email = 'admin@foodprice.local'
  AND NOT EXISTS (
      SELECT 1 FROM collector_assignments ca
      WHERE ca.collector_id = col.id AND ca.market_id = m.id AND ca.is_active = TRUE
  );

-- --- Historique pilote : ON CONFLICT évite le choc V11 (Riz/Bandim/aujourd'hui) ---
INSERT INTO price_entries (product_id, market_id, collector_id, price, unit, price_date, status, confidence_score, comment)
SELECT
    p.id,
    m.id,
    u.id,
    ROUND((v.base_price + v.daily_delta)::numeric, 2),
    v.unit,
    CURRENT_DATE - v.day_offset,
    'APPROVED'::entry_status,
    0.95,
    'Donnée pilote tendance V16'
FROM (VALUES
    ('Riz', 'Mercado de Bandim', 620.00, 'kg', 0, 0.0),
    ('Riz', 'Mercado de Bandim', 620.00, 'kg', 7, 5.0),
    ('Riz', 'Mercado de Bandim', 620.00, 'kg', 14, 8.0),
    ('Riz', 'Mercado de Bandim', 620.00, 'kg', 21, 12.0),
    ('Riz', 'Mercado de Bandim', 620.00, 'kg', 28, 15.0),
    ('Lait', 'Mercado de Bandim', 1050.00, 'L', 0, 0.0),
    ('Lait', 'Mercado de Bandim', 1050.00, 'L', 7, -10.0),
    ('Lait', 'Mercado de Bandim', 1050.00, 'L', 14, 5.0),
    ('Lait', 'Mercado de Bandim', 1050.00, 'L', 21, 20.0),
    ('Lait', 'Mercado de Bandim', 1050.00, 'L', 28, 35.0)
) AS v(product_name, market_name, base_price, unit, day_offset, daily_delta)
JOIN products p ON p.name = v.product_name
JOIN markets m ON m.name = v.market_name
JOIN cities c ON c.id = m.city_id AND c.name = 'Bissau' AND c.country_code = 'GNB'
JOIN users u ON u.email = 'collector@foodprice.local'
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'collector@foodprice.local')
ON CONFLICT (product_id, market_id, collector_id, price_date) DO NOTHING;

-- --- Soldater V16 dans flyway_schema_history ---
DELETE FROM flyway_schema_history
WHERE version = '16' AND success = FALSE;

INSERT INTO flyway_schema_history (
    installed_rank,
    version,
    description,
    type,
    script,
    checksum,
    installed_by,
    installed_on,
    execution_time,
    success
)
SELECT
    (SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history),
    '16',
    'pilot guinea bissau enrichment',
    'SQL',
    'V16__pilot_guinea_bissau_enrichment.sql',
    NULL,
    CURRENT_USER,
    NOW(),
    0,
    TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM flyway_schema_history WHERE version = '16' AND success = TRUE
);

COMMIT;

-- Ensuite (hôte / flyway-init) :
--   flyway repair && flyway migrate
-- → checksum V16 realigné, V17 appliquée.
