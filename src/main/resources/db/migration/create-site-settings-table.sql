-- Create site_settings table if it doesn't exist
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_tables WHERE schemaname = 'public' AND tablename = 'site_settings') THEN
        CREATE TABLE site_settings (
            id BIGSERIAL PRIMARY KEY,
            setting_key VARCHAR(100) NOT NULL UNIQUE,
            setting_value TEXT,
            is_active BOOLEAN DEFAULT TRUE
        );
        
        -- Create index on setting_key for faster lookups
        CREATE INDEX IF NOT EXISTS idx_site_settings_key ON site_settings(setting_key);
        CREATE INDEX IF NOT EXISTS idx_site_settings_active ON site_settings(is_active);
        
        RAISE NOTICE 'Table site_settings created successfully';
    ELSE
        RAISE NOTICE 'Table site_settings already exists';
    END IF;
END $$;

-- Insert default settings (only if they don't exist)
INSERT INTO site_settings (setting_key, setting_value, is_active) VALUES
    ('about_us', 'Your one-stop shop for electronics, kids kits, car rentals, and fresh food packages. Quality products with exceptional service.', TRUE),
    ('contact_email', 'support@shoppingassistant.com', TRUE),
    ('contact_phone', '', TRUE),
    ('contact_address', '', TRUE),
    ('facebook_url', '', TRUE),
    ('twitter_url', '', TRUE),
    ('instagram_url', '', TRUE),
    ('show_about_us', 'true', TRUE),
    ('show_contact_us', 'true', TRUE),
    ('show_connect_with_us', 'true', TRUE)
ON CONFLICT (setting_key) DO NOTHING;
