ALTER TABLE orders DROP CONSTRAINT ck_order_amounts;
ALTER TABLE orders DROP COLUMN wallet_amount;
ALTER TABLE orders DROP COLUMN gateway_amount;
ALTER TABLE orders
    ADD CONSTRAINT ck_order_amounts
    CHECK (subtotal >= 0 AND shipping_cost >= 0 AND total >= 0);

DROP TABLE wallet_transactions;
DROP TABLE wallets;
