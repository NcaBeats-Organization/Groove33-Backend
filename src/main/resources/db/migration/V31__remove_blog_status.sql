UPDATE blog_posts SET published_at = COALESCE(published_at, now()) WHERE status = 'DRAFT';
UPDATE blog_posts SET deleted_at = now() WHERE status = 'ARCHIVED' AND deleted_at IS NULL;

ALTER TABLE blog_posts DROP CONSTRAINT IF EXISTS ck_blog_status;
ALTER TABLE blog_posts DROP COLUMN IF EXISTS status;
