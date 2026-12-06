ALTER TABLE products ADD COLUMN sale_price numeric(12, 2);

UPDATE products
SET sale_price = CASE sku
        WHEN 'G33-001' THEN 27990
        WHEN 'G33-005' THEN 28990
        WHEN 'G33-008' THEN 35990
        WHEN 'G33-009' THEN 35990
        WHEN 'G33-013' THEN 41990
        WHEN 'G33-015' THEN 31990
        WHEN 'G33-017' THEN 34990
        WHEN 'G33-021' THEN 24990
        WHEN 'G33-022' THEN 30990
        WHEN 'G33-025' THEN 52990
        ELSE NULL
    END,
    discount_percent = CASE sku
        WHEN 'G33-001' THEN 15
        WHEN 'G33-005' THEN 17
        WHEN 'G33-008' THEN 10
        WHEN 'G33-009' THEN 16
        WHEN 'G33-013' THEN 16
        WHEN 'G33-015' THEN 11
        WHEN 'G33-017' THEN 16
        WHEN 'G33-021' THEN 16
        WHEN 'G33-022' THEN 11
        WHEN 'G33-025' THEN 15
        ELSE 0
    END
WHERE sku IN (
    'G33-001', 'G33-005', 'G33-008', 'G33-009', 'G33-013',
    'G33-015', 'G33-017', 'G33-021', 'G33-022', 'G33-025'
);

ALTER TABLE products
    ADD CONSTRAINT ck_product_sale_price
    CHECK (sale_price IS NULL OR (sale_price > 0 AND sale_price < price));
