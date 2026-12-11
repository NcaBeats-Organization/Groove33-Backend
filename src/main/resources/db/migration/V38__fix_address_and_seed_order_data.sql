UPDATE addresses a
SET recipient = trim(up.first_name || ' ' || up.last_name)
FROM user_profiles up, users u
WHERE a.user_id = u.id
  AND up.user_id = u.id
  AND u.role = 'CLIENTE'
  AND up.first_name IS NOT NULL
  AND up.last_name IS NOT NULL
  AND a.recipient = up.first_name;

UPDATE orders
SET shipping_cost = 4990,
    total = subtotal + 4990
WHERE order_number IN ('G33-1042', 'G33-0987', 'G33-0954')
  AND shipping_cost = 0
  AND subtotal < 60000;

UPDATE payments p
SET amount = o.total
FROM orders o
WHERE p.order_id = o.id
  AND o.order_number IN ('G33-1042', 'G33-0987', 'G33-0954');
