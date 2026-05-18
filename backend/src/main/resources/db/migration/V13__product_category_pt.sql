-- V13 – Libellés de catégorie en portugais (category_pt)

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS category_pt VARCHAR(100);

UPDATE products SET category_pt = 'Cereais' WHERE category = 'Céréales' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Óleos' WHERE category = 'Huiles' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Legumes' WHERE category = 'Légumes' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Mercearia' WHERE category = 'Épicerie' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Leguminosas' WHERE category = 'Légumineuses' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Carnes' WHERE category = 'Viandes' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Peixes' WHERE category = 'Poissons' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Produtos lácteos' WHERE category = 'Produits laitiers' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Padaria' WHERE category = 'Boulangerie' AND (category_pt IS NULL OR category_pt = '');
UPDATE products SET category_pt = 'Higiene' WHERE category = 'Hygiène' AND (category_pt IS NULL OR category_pt = '');
