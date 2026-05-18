-- V14 – Descriptions produits en portugais

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS description_pt TEXT;

UPDATE products SET description_pt = 'Arroz branco de grão longo'
WHERE description = 'Riz blanc long grain' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Óleo vegetal'
WHERE description = 'Huile végétale' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Tomate fresca'
WHERE description = 'Tomate fraîche' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Cebola amarela'
WHERE description = 'Oignon jaune' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Farinha de trigo'
WHERE description = 'Farine de blé' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Açúcar branco cristalizado'
WHERE description = 'Sucre blanc cristallisé' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Sal iodado'
WHERE description = 'Sel iodé' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Feijão vermelho seco'
WHERE description = 'Haricots rouges secs' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Frango inteiro fresco'
WHERE description = 'Poulet entier frais' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Peixe fresco do dia'
WHERE description = 'Poisson frais du jour' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Batata local'
WHERE description = 'Pomme de terre locale' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Pimenta vermelha'
WHERE description = 'Piment rouge' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Leite UHT'
WHERE description = 'Lait UHT' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Pão de forma'
WHERE description = 'Pain de mie' AND (description_pt IS NULL OR description_pt = '');

UPDATE products SET description_pt = 'Sabão doméstico'
WHERE description = 'Savon de ménage' AND (description_pt IS NULL OR description_pt = '');
