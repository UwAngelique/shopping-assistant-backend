-- Add payment_method column to order_transaction table
ALTER TABLE order_transaction ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50);

-- Create payment_settings table if not exists
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_tables WHERE schemaname = 'public' AND tablename = 'payment_settings') THEN
        CREATE TABLE payment_settings (
            id BIGSERIAL PRIMARY KEY,
            payment_method VARCHAR(50) NOT NULL UNIQUE,
            payment_value VARCHAR(100),
            is_active BOOLEAN DEFAULT TRUE,
            display_name VARCHAR(100)
        );
        
        CREATE INDEX IF NOT EXISTS idx_payment_settings_active ON payment_settings(is_active);
        
        RAISE NOTICE 'Table payment_settings created successfully';
    ELSE
        RAISE NOTICE 'Table payment_settings already exists';
    END IF;
END $$;
