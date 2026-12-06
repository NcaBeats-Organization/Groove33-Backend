ALTER TABLE orders DROP CONSTRAINT IF EXISTS ck_order_payment_status;
ALTER TABLE orders DROP COLUMN payment_status;
