DROP INDEX IF EXISTS idx_products_featured;
ALTER TABLE products DROP COLUMN IF EXISTS featured;
