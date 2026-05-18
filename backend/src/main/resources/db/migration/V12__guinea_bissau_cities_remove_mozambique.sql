-- V12 – Retrait du Mozambique (MOZ) et extension des villes de Guinée-Bissau (GNB)
-- Supprime les données liées aux villes MOZ, puis ajoute les principales villes du pays.

-- ---------------------------------------------------------------------------
-- 1. Suppression des données Mozambique (ordre respectant les clés étrangères)
-- ---------------------------------------------------------------------------

DELETE FROM price_validations
WHERE entry_id IN (
    SELECT pe.id
    FROM price_entries pe
    INNER JOIN markets m ON m.id = pe.market_id
    INNER JOIN cities c ON c.id = m.city_id
    WHERE c.country_code = 'MOZ'
);

DELETE FROM audit_logs
WHERE entity_type = 'price_entries'
  AND entity_id IN (
      SELECT pe.id
      FROM price_entries pe
      INNER JOIN markets m ON m.id = pe.market_id
      INNER JOIN cities c ON c.id = m.city_id
      WHERE c.country_code = 'MOZ'
  );

DELETE FROM price_entries
WHERE market_id IN (
    SELECT m.id
    FROM markets m
    INNER JOIN cities c ON c.id = m.city_id
    WHERE c.country_code = 'MOZ'
);

DELETE FROM collector_assignments
WHERE market_id IN (
    SELECT m.id
    FROM markets m
    INNER JOIN cities c ON c.id = m.city_id
    WHERE c.country_code = 'MOZ'
);

DELETE FROM alert_notifications
WHERE alert_id IN (
    SELECT a.id
    FROM alerts a
    WHERE a.city_id IN (SELECT id FROM cities WHERE country_code = 'MOZ')
       OR a.market_id IN (
           SELECT m.id
           FROM markets m
           INNER JOIN cities c ON c.id = m.city_id
           WHERE c.country_code = 'MOZ'
       )
);

DELETE FROM alerts
WHERE city_id IN (SELECT id FROM cities WHERE country_code = 'MOZ')
   OR market_id IN (
       SELECT m.id
       FROM markets m
       INNER JOIN cities c ON c.id = m.city_id
       WHERE c.country_code = 'MOZ'
   );

DELETE FROM markets
WHERE city_id IN (SELECT id FROM cities WHERE country_code = 'MOZ');

DELETE FROM cities
WHERE country_code = 'MOZ';

-- ---------------------------------------------------------------------------
-- 2. Nouvelles villes de Guinée-Bissau (Bissau déjà insérée en V11)
-- ---------------------------------------------------------------------------

INSERT INTO cities (name, region, country_code)
SELECT v.name, v.region, 'GNB'
FROM (VALUES
    ('Bafatá', 'Bafatá'),
    ('Gabú', 'Gabú'),
    ('Cacheu', 'Cacheu'),
    ('Bolama', 'Bolama'),
    ('Buba', 'Quinara'),
    ('Farim', 'Oio'),
    ('Catió', 'Tombali'),
    ('Mansôa', 'Oio'),
    ('Bubaque', 'Bolama'),
    ('São Domingos', 'Cacheu'),
    ('Bissorã', 'Oio'),
    ('Quebo', 'Quinara')
) AS v(name, region)
WHERE NOT EXISTS (
    SELECT 1 FROM cities c
    WHERE c.name = v.name AND c.country_code = 'GNB'
);

-- ---------------------------------------------------------------------------
-- 3. Marchés de démonstration (un marché principal par ville hors Bissau)
-- ---------------------------------------------------------------------------

INSERT INTO markets (name, city_id, address, lat, lng, market_type, schedule)
SELECT v.name, c.id, v.address, v.lat, v.lng, v.market_type::market_type, v.schedule::jsonb
FROM (VALUES
    (
        'Mercado Central de Bafatá',
        'Bafatá',
        'Centro, Bafatá',
        12.166700,
        -14.666700,
        'DAILY',
        '{"lun":"06:00-18:00","mar":"06:00-18:00","mer":"06:00-18:00","jeu":"06:00-18:00","ven":"06:00-18:00","sam":"06:00-14:00"}'
    ),
    (
        'Mercado de Gabú',
        'Gabú',
        'Bairro de Cuntum, Gabú',
        12.283300,
        -14.216700,
        'DAILY',
        '{"lun":"06:00-18:00","mar":"06:00-18:00","mer":"06:00-18:00","jeu":"06:00-18:00","ven":"06:00-18:00","sam":"06:00-15:00"}'
    ),
    (
        'Mercado de Cacheu',
        'Cacheu',
        'Centro histórico, Cacheu',
        12.270800,
        -16.165300,
        'DAILY',
        '{"lun":"06:00-17:30","mar":"06:00-17:30","mer":"06:00-17:30","jeu":"06:00-17:30","ven":"06:00-17:30","sam":"06:00-13:00"}'
    ),
    (
        'Mercado de Bolama',
        'Bolama',
        'Ilha de Bolama',
        11.577200,
        -15.476100,
        'WEEKLY',
        '{"qua":"07:00-15:00","sab":"07:00-16:00"}'
    ),
    (
        'Mercado de Buba',
        'Buba',
        'Centro, Buba',
        11.588900,
        -14.995000,
        'DAILY',
        '{"lun":"06:00-17:00","mar":"06:00-17:00","mer":"06:00-17:00","jeu":"06:00-17:00","ven":"06:00-17:00","sam":"06:00-12:00"}'
    ),
    (
        'Mercado de Farim',
        'Farim',
        'Centro, Farim',
        12.483300,
        -15.216700,
        'DAILY',
        '{"lun":"06:00-18:00","mar":"06:00-18:00","mer":"06:00-18:00","jeu":"06:00-18:00","ven":"06:00-18:00","sam":"06:00-14:00"}'
    ),
    (
        'Mercado de Catió',
        'Catió',
        'Centro, Catió',
        11.278900,
        -15.253100,
        'DAILY',
        '{"lun":"06:00-17:30","mar":"06:00-17:30","mer":"06:00-17:30","jeu":"06:00-17:30","ven":"06:00-17:30","sam":"06:00-13:00"}'
    ),
    (
        'Mercado de Mansôa',
        'Mansôa',
        'Centro, Mansôa',
        12.471900,
        -15.318900,
        'DAILY',
        '{"lun":"06:00-17:00","mar":"06:00-17:00","mer":"06:00-17:00","jeu":"06:00-17:00","ven":"06:00-17:00","sam":"06:00-12:00"}'
    ),
    (
        'Mercado de Bubaque',
        'Bubaque',
        'Centro, Ilha de Bubaque',
        11.283300,
        -15.833300,
        'WEEKLY',
        '{"mar":"07:00-14:00","ven":"07:00-15:00","sab":"07:00-16:00"}'
    ),
    (
        'Mercado de São Domingos',
        'São Domingos',
        'Centro, São Domingos',
        12.404400,
        -16.137800,
        'DAILY',
        '{"lun":"06:00-17:00","mar":"06:00-17:00","mer":"06:00-17:00","jeu":"06:00-17:00","ven":"06:00-17:00","sam":"06:00-12:00"}'
    ),
    (
        'Mercado de Bissorã',
        'Bissorã',
        'Centro, Bissorã',
        12.466700,
        -15.450000,
        'DAILY',
        '{"lun":"06:00-17:00","mar":"06:00-17:00","mer":"06:00-17:00","jeu":"06:00-17:00","ven":"06:00-17:00","sam":"06:00-12:00"}'
    ),
    (
        'Mercado de Quebo',
        'Quebo',
        'Centro, Quebo',
        11.333300,
        -14.933300,
        'WEEKLY',
        '{"qui":"06:00-16:00","sab":"06:00-17:00"}'
    )
) AS v(name, city_name, address, lat, lng, market_type, schedule)
INNER JOIN cities c ON c.name = v.city_name AND c.country_code = 'GNB'
WHERE NOT EXISTS (
    SELECT 1 FROM markets mk
    WHERE mk.name = v.name AND mk.city_id = c.id
);

-- Relevés indicatifs (XOF) sur quelques marchés intérieurs
INSERT INTO price_entries (product_id, market_id, collector_id, price, unit, price_date, status, confidence_score, comment)
SELECT
    p.id,
    m.id,
    u.id,
    v.price,
    v.unit,
    CURRENT_DATE,
    v.status::entry_status,
    v.confidence,
    v.comment
FROM (VALUES
    ('Riz', 'Mercado Central de Bafatá', 520.00, 'kg', 'APPROVED', 0.95, 'Arroz local'),
    ('Huile de cuisine', 'Mercado Central de Bafatá', 1100.00, 'L', 'APPROVED', 0.92, NULL),
    ('Tomate', 'Mercado de Gabú', 450.00, 'kg', 'PENDING', 0.88, 'Tomate de saison'),
    ('Oignon', 'Mercado de Gabú', 380.00, 'kg', 'APPROVED', 0.90, NULL),
    ('Farine', 'Mercado de Cacheu', 400.00, 'kg', 'APPROVED', 0.94, NULL),
    ('Sucre', 'Mercado de Catió', 350.00, 'kg', 'PENDING', 0.87, NULL),
    ('Poulet', 'Mercado de Farim', 1800.00, 'kg', 'APPROVED', 0.91, 'Frango fresco'),
    ('Poisson', 'Mercado de Buba', 2100.00, 'kg', 'APPROVED', 0.89, 'Peixe do rio')
) AS v(product_name, market_name, price, unit, status, confidence, comment)
INNER JOIN products p ON p.name = v.product_name
INNER JOIN markets m ON m.name = v.market_name
INNER JOIN users u ON u.email = 'collector@foodprice.local'
WHERE NOT EXISTS (
    SELECT 1
    FROM price_entries pe
    WHERE pe.product_id = p.id
      AND pe.market_id = m.id
      AND pe.collector_id = u.id
      AND pe.price_date = CURRENT_DATE
);
