UPDATE user_profiles up
SET company_name = 'Frecuencia Austral'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor3@duoc.cl';

UPDATE order_items oi
SET seller_id = p.seller_id,
    seller_name = COALESCE(
        (SELECT up.company_name
         FROM user_profiles up
         WHERE up.user_id = p.seller_id),
        (SELECT NULLIF(trim(concat_ws(' ', up.first_name, up.last_name)), '')
         FROM user_profiles up
         WHERE up.user_id = p.seller_id),
        (SELECT u.email
         FROM users u
         WHERE u.id = p.seller_id)
    )
FROM products p
WHERE oi.product_id = p.id
  AND (oi.seller_id IS NULL OR oi.seller_name IS NULL);

UPDATE order_items oi
SET seller_name = up.company_name
FROM user_profiles up
WHERE oi.seller_id = up.user_id
  AND up.company_name IS NOT NULL
  AND up.company_name <> oi.seller_name;
