ALTER TABLE categories ADD COLUMN image_url varchar(500);

UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/jazz.webp' WHERE slug = 'jazz';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/rock.webp' WHERE slug = 'rock';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/soul-funk.webp' WHERE slug = 'soul-funk';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/electronica.webp' WHERE slug = 'electronica';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/hip-hop.webp' WHERE slug = 'hip-hop';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/latinoamerica.webp' WHERE slug = 'latinoamerica';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/metal.webp' WHERE slug = 'metal';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/pop.webp' WHERE slug = 'pop';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/punk.webp' WHERE slug = 'punk';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/reggae.webp' WHERE slug = 'reggae';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/blues.webp' WHERE slug = 'blues';
UPDATE categories SET image_url = 'https://pub-33e19568f38c4713ae220f5468ea222e.r2.dev/categories/indie.webp' WHERE slug = 'indie';
