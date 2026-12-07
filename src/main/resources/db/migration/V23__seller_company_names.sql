ALTER TABLE user_profiles ADD COLUMN company_name varchar(120);

UPDATE user_profiles up
SET company_name = 'Empresa X'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor1@duoc.cl';

UPDATE user_profiles up
SET company_name = 'Empresa Y'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor2@duoc.cl';
