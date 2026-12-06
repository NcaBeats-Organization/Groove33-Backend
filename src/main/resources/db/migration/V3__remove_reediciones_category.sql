DELETE FROM categories c
WHERE c.slug = 'reediciones'
  AND NOT EXISTS (
      SELECT 1 FROM products p WHERE p.category_id = c.id
  );
