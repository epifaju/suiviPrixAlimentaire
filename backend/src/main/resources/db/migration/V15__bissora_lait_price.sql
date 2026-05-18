-- Relevé de démonstration : Lait au marché de Bissorã

INSERT INTO price_entries (product_id, market_id, collector_id, price, unit, price_date, status, confidence_score, comment)
SELECT
    p.id,
    m.id,
    u.id,
    1150.00,
    'L',
    CURRENT_DATE,
    'APPROVED'::entry_status,
    0.96,
    'Leite UHT 1 L'
FROM products p
CROSS JOIN markets m
CROSS JOIN users u
WHERE p.name = 'Lait'
  AND m.name = 'Mercado de Bissorã'
  AND u.email = 'collector@foodprice.local'
  AND NOT EXISTS (
      SELECT 1
      FROM price_entries pe
      WHERE pe.product_id = p.id
        AND pe.market_id = m.id
        AND pe.collector_id = u.id
        AND pe.price_date = CURRENT_DATE
  );
