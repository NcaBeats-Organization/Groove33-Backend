ALTER TABLE blog_posts ADD COLUMN content text;

UPDATE blog_posts b
SET content = COALESCE((
    SELECT string_agg(p.body, E'\n\n' ORDER BY p.position)
    FROM blog_paragraphs p
    WHERE p.blog_post_id = b.id
), '');

ALTER TABLE blog_posts ALTER COLUMN content SET NOT NULL;

DROP TABLE blog_paragraphs;
