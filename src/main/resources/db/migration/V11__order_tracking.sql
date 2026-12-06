ALTER TABLE orders DROP CONSTRAINT IF EXISTS ck_order_status;
ALTER TABLE orders
    ADD CONSTRAINT ck_order_status
    CHECK (status IN ('PENDING_PAYMENT', 'PAID', 'PREPARING', 'SHIPPED', 'IN_TRANSIT',
                      'DELIVERED', 'PAYMENT_FAILED', 'CANCELLED', 'REFUNDED'));

ALTER TABLE orders ADD COLUMN tracking_code varchar(40) UNIQUE;
ALTER TABLE orders ADD COLUMN estimated_delivery_at timestamptz;
ALTER TABLE orders ADD COLUMN status_changed_at timestamptz;
UPDATE orders SET status_changed_at = COALESCE(updated_at, created_at, now());
ALTER TABLE orders ALTER COLUMN status_changed_at SET NOT NULL;

UPDATE orders
SET tracking_code = 'G33-TRK-' || regexp_replace(order_number, '^G33-', '')
WHERE status IN ('PAID', 'PREPARING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED')
  AND tracking_code IS NULL;

UPDATE orders
SET estimated_delivery_at = COALESCE(created_at, now()) + interval '3 days'
WHERE status IN ('PAID', 'PREPARING', 'SHIPPED', 'IN_TRANSIT', 'DELIVERED')
  AND estimated_delivery_at IS NULL;

CREATE TABLE order_status_events (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id    bigint NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    status      varchar(30) NOT NULL,
    note        varchar(300),
    occurred_at timestamptz NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_order_status_event CHECK (status IN ('PENDING_PAYMENT', 'PAID', 'PREPARING', 'SHIPPED',
                                                       'IN_TRANSIT', 'DELIVERED', 'PAYMENT_FAILED',
                                                       'CANCELLED', 'REFUNDED'))
);
CREATE INDEX idx_order_status_events_order ON order_status_events(order_id, occurred_at);

INSERT INTO order_status_events (order_id, status, note, occurred_at, created_at, updated_at)
SELECT id, status, 'Estado migrado', status_changed_at, now(), now()
FROM orders;
