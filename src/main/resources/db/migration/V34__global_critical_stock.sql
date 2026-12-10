UPDATE products SET stock = stock + 7 WHERE deleted_at IS NULL;

UPDATE products SET stock = 5 WHERE sku = 'G33-001';
UPDATE products SET stock = 4 WHERE sku = 'G33-010';
UPDATE products SET stock = 3 WHERE sku = 'G33-020';
UPDATE products SET stock = 2 WHERE sku = 'G33-025';
UPDATE products SET stock = 0 WHERE sku = 'G33-030';

ALTER TABLE products DROP CONSTRAINT IF EXISTS ck_product_critical_stock;
ALTER TABLE products DROP COLUMN IF EXISTS critical_stock;
