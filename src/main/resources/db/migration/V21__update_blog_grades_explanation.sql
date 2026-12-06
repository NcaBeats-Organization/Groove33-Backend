UPDATE blog_paragraphs bp
SET body = $$M significa mint, o precintado: sellado, sin abrir. Si un vendedor dice M y la funda está abierta, no es M. Así de simple.$$,
    updated_at = now()
FROM blog_posts b
WHERE bp.blog_post_id = b.id
  AND b.slug = 'como-leer-grados-vinilo'
  AND bp.position = 1;

UPDATE blog_paragraphs bp
SET body = $$NM, o near mint, significa casi nuevo: puede tener una marca mínima, pero no debería sonar mal. Es el grado que más se usa y el que más se malinterpreta.$$,
    updated_at = now()
FROM blog_posts b
WHERE bp.blog_post_id = b.id
  AND b.slug = 'como-leer-grados-vinilo'
  AND bp.position = 2;

UPDATE blog_paragraphs bp
SET body = $$VG+ significa very good plus, o muy bueno: es una copia con uso ligero. Puede tener marcas mínimas, algo de ruido de superficie o una carátula con desgaste, pero debería seguir siendo perfectamente disfrutable.$$,
    updated_at = now()
FROM blog_posts b
WHERE bp.blog_post_id = b.id
  AND b.slug = 'como-leer-grados-vinilo'
  AND bp.position = 3;

UPDATE blog_paragraphs bp
SET body = $$VG significa very good, o bueno con desgaste: ya habla de marcas visibles y ruido audible. No es basura, pero sí requiere que el comprador sepa a qué se enfrenta. Siempre pide fotos y, si es posible, un audio.$$,
    updated_at = now()
FROM blog_posts b
WHERE bp.blog_post_id = b.id
  AND b.slug = 'como-leer-grados-vinilo'
  AND bp.position = 4;

INSERT INTO blog_paragraphs (blog_post_id, position, body)
SELECT b.id, 5, $$En resumen: M = precintado; NM = casi nuevo; VG+ = muy bueno; VG = bueno con desgaste. Si tienes dudas, revisa siempre fotos y pide audio antes de comprar.$$
FROM blog_posts b
WHERE b.slug = 'como-leer-grados-vinilo'
  AND NOT EXISTS (
      SELECT 1
      FROM blog_paragraphs bp
      WHERE bp.blog_post_id = b.id
        AND bp.position = 5
  );

UPDATE blog_posts
SET updated_at = now()
WHERE slug = 'como-leer-grados-vinilo';
