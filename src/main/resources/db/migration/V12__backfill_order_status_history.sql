UPDATE order_status_events
SET note = CASE status
    WHEN 'PENDING_PAYMENT' THEN 'Pedido creado'
    WHEN 'PAID' THEN 'Recibimos tu pago'
    WHEN 'PREPARING' THEN 'Estamos preparando tu pedido'
    WHEN 'SHIPPED' THEN 'Tu pedido salió de la bodega'
    WHEN 'IN_TRANSIT' THEN 'Tu pedido va en camino'
    WHEN 'DELIVERED' THEN 'Tu pedido fue entregado'
    WHEN 'PAYMENT_FAILED' THEN 'El pago no se completó'
    WHEN 'CANCELLED' THEN 'Pedido cancelado'
    WHEN 'REFUNDED' THEN 'Pedido reembolsado'
    ELSE note
END
WHERE note = 'Estado migrado';

WITH steps(status, label, step) AS (
    VALUES
        ('PENDING_PAYMENT', 'Pedido creado', 0),
        ('PAID', 'Recibimos tu pago', 1),
        ('PREPARING', 'Estamos preparando tu pedido', 2),
        ('SHIPPED', 'Tu pedido salió de la bodega', 3),
        ('IN_TRANSIT', 'Tu pedido va en camino', 4),
        ('DELIVERED', 'Tu pedido fue entregado', 5)
),
orders_steps AS (
    SELECT o.id,
           s.status,
           s.label,
           s.step,
           o.status_changed_at,
           CASE o.status
               WHEN 'PAID' THEN 1
               WHEN 'PREPARING' THEN 2
               WHEN 'SHIPPED' THEN 3
               WHEN 'IN_TRANSIT' THEN 4
               WHEN 'DELIVERED' THEN 5
               ELSE -1
           END AS current_step
    FROM orders o
    CROSS JOIN steps s
    WHERE o.status IN ('PAID', 'PREPARING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED')
)
INSERT INTO order_status_events (order_id, status, note, occurred_at, created_at, updated_at)
SELECT os.id,
       os.status,
       os.label,
       os.status_changed_at - ((os.current_step - os.step) * interval '10 minutes'),
       now(),
       now()
FROM orders_steps os
WHERE os.step <= os.current_step
  AND NOT EXISTS (
      SELECT 1
      FROM order_status_events e
      WHERE e.order_id = os.id AND e.status = os.status
  );
