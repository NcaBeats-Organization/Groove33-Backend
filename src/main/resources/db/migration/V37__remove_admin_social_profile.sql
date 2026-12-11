DELETE FROM addresses
WHERE user_id IN (SELECT id FROM users WHERE role = 'ADMIN');

DELETE FROM user_profiles
WHERE user_id IN (SELECT id FROM users WHERE role = 'ADMIN');
