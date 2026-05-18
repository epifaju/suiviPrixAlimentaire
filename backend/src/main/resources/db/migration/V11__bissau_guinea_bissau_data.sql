-- V11__bissau_guinea_bissau_data.sql
-- Ville de Bissau (Guinée-Bissau) : marchés et relevés de prix de démonstration
-- Prix indicatifs en franc CFA (XOF), cohérents avec le marché local (2025-2026)

INSERT INTO cities (name, region, country_code)
SELECT 'Bissau', 'Bissau', 'GNB'
WHERE NOT EXISTS (
    SELECT 1 FROM cities WHERE name = 'Bissau' AND country_code = 'GNB'
);

-- Marchés de Bissau (coordonnées WGS84)
INSERT INTO markets (name, city_id, address, lat, lng, market_type, schedule)
SELECT v.name, c.id, v.address, v.lat, v.lng, v.market_type::market_type, v.schedule::jsonb
FROM (VALUES
    (
        'Mercado de Bandim',
        'Bairro de Bandim, Bissau',
        11.858800,
        -15.587500,
        'DAILY',
        '{"lun":"06:00-19:00","mar":"06:00-19:00","mer":"06:00-19:00","jeu":"06:00-19:00","ven":"06:00-19:00","sam":"06:00-18:00","dim":"07:00-13:00"}'
    ),
    (
        'Mercado de Pentenchu',
        'Bairro de Pentenchu, Bissau',
        11.872100,
        -15.601200,
        'DAILY',
        '{"lun":"05:30-18:00","mar":"05:30-18:00","mer":"05:30-18:00","jeu":"05:30-18:00","ven":"05:30-18:00","sam":"05:30-17:00"}'
    ),
    (
        'Mercado de Ajuda',
        'Bairro de Ajuda, Bissau',
        11.851200,
        -15.592800,
        'DAILY',
        '{"lun":"06:00-18:00","mar":"06:00-18:00","mer":"06:00-18:00","jeu":"06:00-18:00","ven":"06:00-18:00","sam":"06:00-14:00"}'
    ),
    (
        'Mercado de Luanda',
        'Bairro de Luanda, Bissau',
        11.867400,
        -15.579600,
        'DAILY',
        '{"lun":"06:00-17:30","mar":"06:00-17:30","mer":"06:00-17:30","jeu":"06:00-17:30","ven":"06:00-17:30","sam":"06:00-13:00"}'
    ),
    (
        'Mercado 17 de Setembro',
        'Centro da cidade, Av. Amílcar Cabral, Bissau',
        11.863500,
        -15.597800,
        'DAILY',
        '{"lun":"07:00-18:00","mar":"07:00-18:00","mer":"07:00-18:00","jeu":"07:00-18:00","ven":"07:00-18:00","sam":"07:00-15:00"}'
    ),
    (
        'Mercado de Bra',
        'Bairro de Bra, Bissau',
        11.848900,
        -15.605100,
        'WEEKLY',
        '{"jeu":"06:00-16:00","ven":"06:00-16:00","sam":"06:00-18:00"}'
    ),
    (
        'Grossiste du Port de Bissau',
        'Zone portuaire, Bissau',
        11.865800,
        -15.578200,
        'WHOLESALE',
        '{"lun":"04:00-11:00","mar":"04:00-11:00","mer":"04:00-11:00","jeu":"04:00-11:00","ven":"04:00-11:00","sam":"05:00-10:00"}'
    ),
    (
        'Supermercado Bissau Centro',
        'Avenida Combatentes da Liberdade, Bissau',
        11.861000,
        -15.594500,
        'SUPERMARKET',
        '{"lun":"08:00-21:00","mar":"08:00-21:00","mer":"08:00-21:00","jeu":"08:00-21:00","ven":"08:00-21:00","sam":"08:00-20:00","dim":"09:00-14:00"}'
    )
) AS v(name, address, lat, lng, market_type, schedule)
CROSS JOIN cities c
WHERE c.name = 'Bissau' AND c.country_code = 'GNB'
  AND NOT EXISTS (
      SELECT 1 FROM markets mk
      JOIN cities c ON c.id = mk.city_id
      WHERE mk.name = 'Mercado de Bandim' AND c.country_code = 'GNB'
  );

-- Affectation collecteur sur le marché principal de Bissau (si compte de test présent)
INSERT INTO collector_assignments (collector_id, market_id, assigned_by, start_date, end_date, is_active)
SELECT
    (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
    (SELECT id FROM markets WHERE name = 'Mercado de Bandim'),
    (SELECT id FROM users WHERE email = 'admin@foodprice.local'),
    CURRENT_DATE - INTERVAL '14 days',
    NULL,
    TRUE
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'collector@foodprice.local')
  AND EXISTS (SELECT 1 FROM markets WHERE name = 'Mercado de Bandim')
  AND NOT EXISTS (
      SELECT 1 FROM collector_assignments ca
      JOIN markets m ON m.id = ca.market_id
      WHERE m.name = 'Mercado de Bandim'
        AND ca.collector_id = (SELECT id FROM users WHERE email = 'collector@foodprice.local')
        AND ca.is_active = TRUE
  );

-- Relevés de prix (valeurs en XOF, produits du référentiel existant)
INSERT INTO price_entries (product_id, market_id, collector_id, price, unit, price_date, status, confidence_score, comment)
SELECT
    p.id,
    m.id,
    u.id,
    v.price,
    v.unit,
    v.price_date,
    v.status::entry_status,
    v.confidence_score,
    v.comment
FROM (VALUES
    ('Riz', 'Mercado de Bandim', 650.00, 'kg', CURRENT_DATE, 'APPROVED', 0.96, 'Arroz importado, sac 25 kg'),
    ('Huile de cuisine', 'Mercado de Bandim', 1450.00, 'L', CURRENT_DATE, 'APPROVED', 0.98, NULL),
    ('Tomate', 'Mercado de Pentenchu', 480.00, 'kg', CURRENT_DATE, 'APPROVED', 0.91, 'Tomate locale'),
    ('Oignon', 'Mercado de Pentenchu', 420.00, 'kg', CURRENT_DATE, 'PENDING', 0.88, NULL),
    ('Farine', 'Mercado de Ajuda', 550.00, 'kg', CURRENT_DATE, 'APPROVED', 0.94, NULL),
    ('Sucre', 'Mercado de Ajuda', 520.00, 'kg', CURRENT_DATE - 1, 'APPROVED', 0.97, NULL),
    ('Haricots', 'Mercado de Luanda', 720.00, 'kg', CURRENT_DATE, 'PENDING', 0.90, 'Feijão vermelho'),
    ('Poulet', 'Mercado de Luanda', 2800.00, 'kg', CURRENT_DATE, 'APPROVED', 0.93, 'Frango fresco'),
    ('Poisson', 'Grossiste du Port de Bissau', 2200.00, 'kg', CURRENT_DATE, 'APPROVED', 0.89, 'Peixe capturado no mesmo dia'),
    ('Pomme de terre', 'Grossiste du Port de Bissau', 380.00, 'kg', CURRENT_DATE, 'PENDING', 0.85, NULL),
    ('Piment', 'Mercado 17 de Setembro', 890.00, 'kg', CURRENT_DATE, 'APPROVED', 0.92, NULL),
    ('Lait', 'Supermercado Bissau Centro', 1100.00, 'L', CURRENT_DATE, 'APPROVED', 1.00, 'Leite UHT 1 L'),
    ('Pain', 'Supermercado Bissau Centro', 250.00, 'unité', CURRENT_DATE, 'APPROVED', 0.99, 'Pão de forma'),
    ('Sel', 'Mercado de Bra', 180.00, 'kg', CURRENT_DATE - 2, 'APPROVED', 0.95, NULL),
    ('Savon', 'Mercado de Bra', 320.00, 'unité', CURRENT_DATE, 'PENDING', 0.87, 'Sabão em barra')
) AS v(product_name, market_name, price, unit, price_date, status, confidence_score, comment)
JOIN products p ON p.name = v.product_name
JOIN markets m ON m.name = v.market_name
JOIN users u ON u.email = 'collector@foodprice.local'
WHERE EXISTS (SELECT 1 FROM cities WHERE name = 'Bissau' AND country_code = 'GNB')
  AND EXISTS (SELECT 1 FROM users WHERE email = 'collector@foodprice.local')
  AND NOT EXISTS (
      SELECT 1 FROM price_entries pe
      JOIN markets m ON m.id = pe.market_id
      JOIN cities c ON c.id = m.city_id
      WHERE c.name = 'Bissau' AND c.country_code = 'GNB'
  );
