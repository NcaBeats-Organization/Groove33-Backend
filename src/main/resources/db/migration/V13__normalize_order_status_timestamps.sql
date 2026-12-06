WITH steps(status, step) AS (
    VALUES
        ('PENDING_PAYMENT', 0),
        ('PAID', 1),
        ('PREPARING', 2),
        ('SHIPPED', 3),
        ('IN_TRANSIT', 4),
        ('DELIVERED', 5)
),
normalized AS (
    SELECT e.id,
           c.status_changed_at - ((CASE c.status
               WHEN 'PAID' THEN 1
               WHEN 'PREPARING' THEN 2
               WHEN 'SHIPPED' THEN 3
               WHEN 'IN_TRANSIT' THEN 4
               WHEN 'DELIVERED' THEN 5
               ELSE -1
           END - s.step) * interval '10 minutes') AS occurred_at
    FROM order_status_events e
    JOIN orders c ON c.id = e.order_id
    JOIN steps s ON s.status = e.status
    WHERE c.status IN ('PAID', 'PREPARING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED')
)
UPDATE order_status_events e
SET occurred_at = n.occurred_at
FROM normalized n
WHERE e.id = n.id;
