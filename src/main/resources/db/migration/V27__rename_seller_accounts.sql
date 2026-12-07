UPDATE user_profiles up
SET first_name = 'Surco', last_name = 'Records'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor1@duoc.cl';

UPDATE user_profiles up
SET first_name = 'Cordillera', last_name = 'Discos'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor2@duoc.cl';

UPDATE user_profiles up
SET first_name = 'Frecuencia', last_name = 'Austral'
FROM users u
WHERE up.user_id = u.id
  AND u.email = 'vendedor3@duoc.cl';
