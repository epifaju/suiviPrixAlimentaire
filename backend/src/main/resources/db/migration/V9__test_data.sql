-- V9__test_data.sql
-- Description: Données de démarrage pour développement et tests
-- Étape 2 – Schéma base de données
-- Date: 2026-05-16
-- Mot de passe des comptes de test : Password123!

INSERT INTO cities (name, region, country_code) VALUES
    ('Maputo', 'Sul', 'MOZ'),
    ('Beira', 'Centro', 'MOZ'),
    ('Nampula', 'Norte', 'MOZ');

INSERT INTO users (email, password_hash, full_name, role, phone) VALUES
    (
        'admin@foodprice.local',
        '$2b$12$Me5YSi9yhM9Jb2Tvd7or7.vGXaqfi8kIhEKqgLL6X4GL13AdbvJkK',
        'Administrateur Système',
        'ADMIN',
        '+258840000001'
    ),
    (
        'collector@foodprice.local',
        '$2b$12$Me5YSi9yhM9Jb2Tvd7or7.vGXaqfi8kIhEKqgLL6X4GL13AdbvJkK',
        'João Collecteur',
        'COLLECTOR',
        '+258840000002'
    ),
    (
        'validator@foodprice.local',
        '$2b$12$Me5YSi9yhM9Jb2Tvd7or7.vGXaqfi8kIhEKqgLL6X4GL13AdbvJkK',
        'Maria Validatrice',
        'VALIDATOR',
        '+258840000003'
    );

INSERT INTO products (name, name_pt, category, default_unit, description) VALUES
    ('Riz', 'Arroz', 'Céréales', 'kg', 'Riz blanc long grain'),
    ('Huile de cuisine', 'Óleo de cozinha', 'Huiles', 'L', 'Huile végétale'),
    ('Tomate', 'Tomate', 'Légumes', 'kg', 'Tomate fraîche'),
    ('Oignon', 'Cebola', 'Légumes', 'kg', 'Oignon jaune'),
    ('Farine', 'Farinha', 'Céréales', 'kg', 'Farine de blé'),
    ('Sucre', 'Açúcar', 'Épicerie', 'kg', 'Sucre blanc cristallisé'),
    ('Sel', 'Sal', 'Épicerie', 'kg', 'Sel iodé'),
    ('Haricots', 'Feijão', 'Légumineuses', 'kg', 'Haricots rouges secs'),
    ('Poulet', 'Frango', 'Viandes', 'kg', 'Poulet entier frais'),
    ('Poisson', 'Peixe', 'Poissons', 'kg', 'Poisson frais du jour'),
    ('Pomme de terre', 'Batata', 'Légumes', 'kg', 'Pomme de terre locale'),
    ('Piment', 'Pimenta', 'Légumes', 'kg', 'Piment rouge'),
    ('Lait', 'Leite', 'Produits laitiers', 'L', 'Lait UHT'),
    ('Pain', 'Pão', 'Boulangerie', 'unité', 'Pain de mie'),
    ('Savon', 'Sabão', 'Hygiène', 'unité', 'Savon de ménage');

INSERT INTO markets (name, city_id, address, lat, lng, market_type, schedule) VALUES
    (
        'Mercado Central de Maputo',
        (SELECT id FROM cities WHERE name = 'Maputo'),
        'Av. 25 de Setembro, Maputo',
        -25.965300,
        32.589200,
        'DAILY',
        '{"lun":"06:00-18:00","mar":"06:00-18:00","mer":"06:00-18:00","jeu":"06:00-18:00","ven":"06:00-18:00","sam":"06:00-14:00"}'
    ),
    (
        'Mercado do Xipamanine',
        (SELECT id FROM cities WHERE name = 'Maputo'),
        'Bairro Xipamanine, Maputo',
        -25.931500,
        32.554800,
        'DAILY',
        '{"lun":"05:00-17:00","mar":"05:00-17:00","mer":"05:00-17:00","jeu":"05:00-17:00","ven":"05:00-17:00","sam":"05:00-13:00"}'
    ),
    (
        'Mercado Municipal da Beira',
        (SELECT id FROM cities WHERE name = 'Beira'),
        'Rua Gonçalo da Silveira, Beira',
        -19.843600,
        34.838900,
        'DAILY',
        '{"lun":"06:00-17:00","mar":"06:00-17:00","mer":"06:00-17:00","jeu":"06:00-17:00","ven":"06:00-17:00"}'
    ),
    (
        'Grossiste Beira',
        (SELECT id FROM cities WHERE name = 'Beira'),
        'Zona industrial, Beira',
        -19.820100,
        34.871200,
        'WHOLESALE',
        '{"lun":"04:00-12:00","mar":"04:00-12:00","mer":"04:00-12:00","jeu":"04:00-12:00","ven":"04:00-12:00"}'
    ),
    (
        'Supermercado Nampula Centro',
        (SELECT id FROM cities WHERE name = 'Nampula'),
        'Av. Eduardo Mondlane, Nampula',
        -15.116500,
        39.266600,
        'SUPERMARKET',
        '{"lun":"08:00-20:00","mar":"08:00-20:00","mer":"08:00-20:00","jeu":"08:00-20:00","ven":"08:00-20:00","sam":"08:00-18:00","dim":"09:00-14:00"}'
    );

INSERT INTO validation_rules (product_id, rule_type, threshold_pct, min_price, max_price, description, created_by) VALUES
    (
        (SELECT id FROM products WHERE name = 'Riz'),
        'MEDIAN_DEVIATION',
        50.00,
        30.00,
        200.00,
        'Écart maximal de 50 % par rapport à la médiane sur 7 jours',
        (SELECT id FROM users WHERE email = 'admin@foodprice.local')
    ),
    (
        NULL,
        'GLOBAL_PRICE_RANGE',
        50.00,
        1.00,
        5000.00,
        'Règle globale de plage de prix pour tous les produits',
        (SELECT id FROM users WHERE email = 'admin@foodprice.local')
    );

INSERT INTO collector_assignments (collector_id, market_id, assigned_by, start_date, end_date, is_active) VALUES
    (
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        (SELECT id FROM markets WHERE name = 'Mercado Central de Maputo'),
        (SELECT id FROM users WHERE email = 'admin@foodprice.local'),
        CURRENT_DATE - INTERVAL '30 days',
        NULL,
        TRUE
    ),
    (
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        (SELECT id FROM markets WHERE name = 'Mercado do Xipamanine'),
        (SELECT id FROM users WHERE email = 'admin@foodprice.local'),
        CURRENT_DATE - INTERVAL '7 days',
        CURRENT_DATE + INTERVAL '60 days',
        TRUE
    );

INSERT INTO price_entries (product_id, market_id, collector_id, price, unit, price_date, status, confidence_score, comment) VALUES
    (
        (SELECT id FROM products WHERE name = 'Riz'),
        (SELECT id FROM markets WHERE name = 'Mercado Central de Maputo'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        85.50, 'kg', CURRENT_DATE, 'PENDING', 0.95, 'Sac de 25 kg divisé au kilo'
    ),
    (
        (SELECT id FROM products WHERE name = 'Huile de cuisine'),
        (SELECT id FROM markets WHERE name = 'Mercado Central de Maputo'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        120.00, 'L', CURRENT_DATE, 'APPROVED', 1.00, NULL
    ),
    (
        (SELECT id FROM products WHERE name = 'Tomate'),
        (SELECT id FROM markets WHERE name = 'Mercado do Xipamanine'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        45.00, 'kg', CURRENT_DATE, 'APPROVED', 0.90, 'Tomates de saison'
    ),
    (
        (SELECT id FROM products WHERE name = 'Oignon'),
        (SELECT id FROM markets WHERE name = 'Mercado do Xipamanine'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        38.75, 'kg', CURRENT_DATE, 'REJECTED', 0.40, 'Prix suspect, photo floue'
    ),
    (
        (SELECT id FROM products WHERE name = 'Farine'),
        (SELECT id FROM markets WHERE name = 'Mercado Municipal da Beira'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        62.00, 'kg', CURRENT_DATE - 1, 'APPROVED', 0.98, NULL
    ),
    (
        (SELECT id FROM products WHERE name = 'Sucre'),
        (SELECT id FROM markets WHERE name = 'Mercado Municipal da Beira'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        55.25, 'kg', CURRENT_DATE, 'PENDING', 0.85, NULL
    ),
    (
        (SELECT id FROM products WHERE name = 'Poulet'),
        (SELECT id FROM markets WHERE name = 'Grossiste Beira'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        210.00, 'kg', CURRENT_DATE, 'PENDING', 0.92, 'Prix gros'
    ),
    (
        (SELECT id FROM products WHERE name = 'Poisson'),
        (SELECT id FROM markets WHERE name = 'Grossiste Beira'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        175.50, 'kg', CURRENT_DATE - 2, 'APPROVED', 0.88, 'Capitaine frais'
    ),
    (
        (SELECT id FROM products WHERE name = 'Lait'),
        (SELECT id FROM markets WHERE name = 'Supermercado Nampula Centro'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        95.00, 'L', CURRENT_DATE, 'REJECTED', 0.55, 'Étiquette illisible'
    ),
    (
        (SELECT id FROM products WHERE name = 'Pain'),
        (SELECT id FROM markets WHERE name = 'Supermercado Nampula Centro'),
        (SELECT id FROM users WHERE email = 'collector@foodprice.local'),
        15.00, 'unité', CURRENT_DATE, 'PENDING', 1.00, 'Pain de mie 500 g'
    );

INSERT INTO price_validations (entry_id, validator_id, action, note, original_price, corrected_price) VALUES
    (
        (SELECT id FROM price_entries WHERE status = 'APPROVED' AND comment IS NULL
            AND product_id = (SELECT id FROM products WHERE name = 'Huile de cuisine') LIMIT 1),
        (SELECT id FROM users WHERE email = 'validator@foodprice.local'),
        'APPROVE',
        'Prix cohérent avec la veille',
        120.00,
        NULL
    ),
    (
        (SELECT id FROM price_entries WHERE status = 'REJECTED'
            AND product_id = (SELECT id FROM products WHERE name = 'Oignon') LIMIT 1),
        (SELECT id FROM users WHERE email = 'validator@foodprice.local'),
        'REJECT',
        'Écart supérieur à 50 % par rapport à la médiane',
        38.75,
        NULL
    );

INSERT INTO audit_logs (user_id, action, entity_type, entity_id, payload, ip_address) VALUES
    (
        (SELECT id FROM users WHERE email = 'admin@foodprice.local'),
        'USER_LOGIN',
        'users',
        (SELECT id FROM users WHERE email = 'admin@foodprice.local'),
        '{"method":"password"}',
        '127.0.0.1'
    ),
    (
        (SELECT id FROM users WHERE email = 'validator@foodprice.local'),
        'PRICE_ENTRY_REJECT',
        'price_entries',
        (SELECT id FROM price_entries WHERE status = 'REJECTED'
            AND product_id = (SELECT id FROM products WHERE name = 'Oignon') LIMIT 1),
        '{"reason":"anomaly_detected"}',
        '192.168.1.10'
    );
