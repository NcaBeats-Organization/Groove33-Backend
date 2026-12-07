ALTER TABLE order_items ADD COLUMN seller_id bigint;
ALTER TABLE order_items ADD COLUMN seller_name varchar(120);

UPDATE order_items oi
SET seller_id = p.seller_id,
    seller_name = COALESCE(
        up.company_name,
        NULLIF(trim(concat_ws(' ', up.first_name, up.last_name)), ''),
        u.email
    )
FROM products p
JOIN users u ON u.id = p.seller_id
LEFT JOIN user_profiles up ON up.user_id = u.id
WHERE oi.product_id = p.id;

CREATE INDEX IF NOT EXISTS idx_order_items_seller_id ON order_items(seller_id);
