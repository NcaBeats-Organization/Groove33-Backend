ALTER TABLE blog_posts ADD COLUMN image_url varchar(500);

UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/fiebre-del-vinilo-en-santiago.webp' WHERE slug = 'fiebre-del-vinilo-en-santiago';
UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/los-jaivas-cordillera.webp' WHERE slug = 'los-jaivas-cordillera';
UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/cinco-discos-soul-setenta.webp' WHERE slug = 'cinco-discos-soul-setenta';
UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/daft-punk-sampler-archivo.webp' WHERE slug = 'daft-punk-sampler-archivo';
UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/como-leer-grados-vinilo.webp' WHERE slug = 'como-leer-grados-vinilo';
UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/entrevista-coleccionista-providencia.webp' WHERE slug = 'entrevista-coleccionista-providencia';
UPDATE blog_posts SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/blogs/covers/regreso-del-siete-pulgadas.webp' WHERE slug = 'regreso-del-siete-pulgadas';
