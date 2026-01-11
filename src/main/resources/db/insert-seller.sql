-- SQL Script to Insert a Seller Account
-- IMPORTANT: Make sure the users table has the required columns (role, employer_id, employee_role)
-- If columns are missing, run: migration/fix-users-table.sql OR quick-fix.sql first
-- 
-- Note: Sellers are administrators of their own store. They can:
-- - Manage categories and products (full CRUD)
-- - View and manage all orders
-- - Update order statuses and payment statuses
-- - View reports (sales, products, payments)
-- - Add employees with varying authorization levels (OWNER, MANAGER, STAFF)

-- Example 1: Insert a single seller account
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    'seller@example.com',                    -- Email (must be unique)
    'seller_password_here',                   -- Password (plain text - should be hashed in production)
    'Seller Full Name',                       -- Full name
    '+1234567890',                            -- Phone (optional, can be NULL)
    '123 Seller Street, City, Country',       -- Address (optional, can be NULL)
    'SELLER',                                 -- Role MUST be 'SELLER' (uppercase)
    CURRENT_TIMESTAMP                         -- Created timestamp
)
ON CONFLICT (email) DO NOTHING;               -- Prevent duplicate if email exists

-- Example 2: Insert multiple sellers
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES 
    ('seller1@example.com', 'password1', 'Seller One', '+1234567891', 'Address 1', 'SELLER', CURRENT_TIMESTAMP),
    ('seller2@example.com', 'password2', 'Seller Two', '+1234567892', 'Address 2', 'SELLER', CURRENT_TIMESTAMP),
    ('seller3@example.com', 'password3', 'Seller Three', '+1234567893', 'Address 3', 'SELLER', CURRENT_TIMESTAMP)
ON CONFLICT (email) DO NOTHING;

-- Example 3: Insert seller with minimal fields (only required)
INSERT INTO users (email, password, name, role, created_at)
VALUES (
    'admin@seller.com',
    'admin123',
    'Admin Seller',
    'SELLER',
    CURRENT_TIMESTAMP
)
ON CONFLICT (email) DO NOTHING;

-- Verify the seller was inserted successfully
SELECT 
    id, 
    email, 
    name, 
    role, 
    phone,
    address,
    employee_role,
    employer_id,
    created_at 
FROM users 
WHERE role = 'SELLER'
ORDER BY created_at DESC;

-- Check all columns in users table
SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;
