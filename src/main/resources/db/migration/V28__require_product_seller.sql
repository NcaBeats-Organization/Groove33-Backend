UPDATE products
SET seller_id = (
    SELECT u.id
    FROM users u
    WHERE u.role = 'VENDEDOR'
      AND u.deleted_at IS NULL
    ORDER BY u.id
    LIMIT 1
)
WHERE seller_id IS NULL;

ALTER TABLE products ALTER COLUMN seller_id SET NOT NULL;
