DROP TABLE IF EXISTS newsletter_subscribers;

ALTER TABLE user_profiles
    DROP COLUMN IF EXISTS newsletter_opt_in,
    DROP COLUMN IF EXISTS price_alerts_opt_in;
