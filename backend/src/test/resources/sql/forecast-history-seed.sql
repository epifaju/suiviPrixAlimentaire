-- ============================================================
-- Fichier : backend/src/test/resources/sql/forecast-history-seed.sql
-- Étape   : P3 – Contournement Flyway V16 (tests forecast)
-- Rôle    : Fixture @Sql — ≥ 4 points APPROVED pour PriceForecastService
-- Usage   : @Sql(scripts = "/sql/forecast-history-seed.sql")
-- Voir    : docs/FLYWAY.md
-- ============================================================
-- Prérequis : schéma + référentiels (produits, marchés Bissau, collecteur) déjà présents.
-- Dates volontairement décalées (J-3 … J-12) pour limiter les collisions avec V11 (CURRENT_DATE).

INSERT INTO price_entries (product_id, market_id, collector_id, price, unit, price_date, status, confidence_score, comment)
SELECT
    p.id,
    m.id,
    u.id,
    v.price,
    'kg',
    CURRENT_DATE - v.day_offset,
    'APPROVED'::entry_status,
    0.95,
    'forecast-history-seed'
FROM (VALUES
    (3, 610.00),
    (5, 615.00),
    (8, 622.00),
    (12, 630.00)
) AS v(day_offset, price)
JOIN products p ON p.name = 'Riz'
JOIN markets m ON m.name = 'Mercado de Bandim'
JOIN cities c ON c.id = m.city_id AND c.name = 'Bissau' AND c.country_code = 'GNB'
JOIN users u ON u.email = 'collector@foodprice.local'
WHERE NOT EXISTS (
    SELECT 1 FROM price_entries pe
    WHERE pe.product_id = p.id
      AND pe.market_id = m.id
      AND pe.collector_id = u.id
      AND pe.price_date = CURRENT_DATE - v.day_offset
);
