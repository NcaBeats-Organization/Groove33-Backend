ALTER TABLE blog_posts DROP CONSTRAINT IF EXISTS ck_blog_category;
DROP INDEX IF EXISTS idx_blog_category;
ALTER TABLE blog_posts DROP COLUMN IF EXISTS category;
ALTER TABLE blog_posts DROP COLUMN IF EXISTS related_product_id;
