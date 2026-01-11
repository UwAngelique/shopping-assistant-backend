-- Quick Fix: Add missing columns and insert a seller
-- Run this SQL directly in PostgreSQL to fix the schema and insert a seller account
-- This is a simpler version that can be copy-pasted directly into psql

-- ========================================
-- PART 1: ADD MISSING COLUMNS
-- ========================================

-- Add 'role' column (if not exists)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'role'
    ) THEN
        ALTER TABLE users ADD COLUMN role VARCHAR(50);
        UPDATE users SET role = 'BUYER';
        ALTER TABLE users ALTER COLUMN role SET NOT NULL;
        ALTER TABLE users ALTER COLUMN role SET DEFAULT 'BUYER';
    ELSE
        UPDATE users SET role = 'BUYER' WHERE role IS NULL OR role = '';
    END IF;
END $$;

-- Add 'employer_id' column (if not exists) - for employees
ALTER TABLE users ADD COLUMN IF NOT EXISTS employer_id BIGINT;

-- Add 'employee_role' column (if not exists) - OWNER, MANAGER, STAFF
ALTER TABLE users ADD COLUMN IF NOT EXISTS employee_role VARCHAR(50);

-- Add foreign key constraint for employer_id (if not exists)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint 
        WHERE conname = 'fk_users_employer'
    ) THEN
        ALTER TABLE users 
        ADD CONSTRAINT fk_users_employer 
        FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE SET NULL;
    END IF;
END $$;

-- Verify columns were added
SELECT 
    column_name, 
    data_type, 
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;

-- ========================================
-- PART 2: INSERT SELLER ACCOUNT
-- ========================================

-- Insert seller account (EDIT THESE VALUES BEFORE RUNNING)
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    'seller@example.com',              -- EDIT: Change to your seller email
    'seller_password',                  -- EDIT: Change to your desired password
    'Seller Full Name',                 -- EDIT: Change to seller name
    '+1234567890',                      -- EDIT: Optional phone number
    '123 Seller Street, City',          -- EDIT: Optional address
    'SELLER',                           -- MUST be 'SELLER' (uppercase)
    CURRENT_TIMESTAMP
)
ON CONFLICT (email) DO UPDATE 
SET role = 'SELLER', 
    name = EXCLUDED.name,
    password = EXCLUDED.password;

-- Verify seller was created
SELECT 
    id, 
    email, 
    name, 
    role, 
    phone,
    created_at 
FROM users 
WHERE role = 'SELLER'
ORDER BY created_at DESC;

-- ========================================
-- SUCCESS MESSAGE
-- ========================================
DO $$
BEGIN
    RAISE NOTICE '========================================';
    RAISE NOTICE 'Migration completed successfully!';
    RAISE NOTICE 'Seller account inserted/updated.';
    RAISE NOTICE 'You can now login as seller at /login';
    RAISE NOTICE '========================================';
END $$;

