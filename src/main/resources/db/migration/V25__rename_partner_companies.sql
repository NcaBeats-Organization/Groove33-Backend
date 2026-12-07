UPDATE user_profiles up
SET company_name = 'Surco Records'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor1@duoc.cl';

UPDATE user_profiles up
SET company_name = 'Cordillera Discos'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor2@duoc.cl';

UPDATE order_items oi
SET seller_name = up.company_name
FROM user_profiles up
WHERE oi.seller_id = up.user_id
  AND up.company_name IS NOT NULL
  AND up.company_name <> oi.seller_name;
