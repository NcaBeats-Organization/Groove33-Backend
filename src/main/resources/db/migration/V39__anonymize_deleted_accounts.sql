DELETE FROM cart_items
WHERE user_id IN (SELECT id FROM users WHERE deleted_at IS NOT NULL);

DELETE FROM addresses
WHERE user_id IN (SELECT id FROM users WHERE deleted_at IS NOT NULL);

DELETE FROM oauth_identities
WHERE user_id IN (SELECT id FROM users WHERE deleted_at IS NOT NULL);

DELETE FROM refresh_tokens
WHERE user_id IN (SELECT id FROM users WHERE deleted_at IS NOT NULL);

DELETE FROM user_profiles
WHERE user_id IN (SELECT id FROM users WHERE deleted_at IS NOT NULL);

UPDATE users
SET email = 'deleted+' || id || '@groove33.invalid'
WHERE deleted_at IS NOT NULL;
