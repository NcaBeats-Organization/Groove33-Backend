DROP INDEX IF EXISTS idx_products_active;
ALTER TABLE users DROP COLUMN active;
ALTER TABLE products DROP COLUMN active;
ALTER TABLE newsletter_subscribers DROP COLUMN active;
