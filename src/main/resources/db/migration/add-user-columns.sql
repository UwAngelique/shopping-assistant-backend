-- Migration Script: Add missing columns to users table
-- This script adds: role, employer_id, employee_role columns
-- Run this BEFORE inserting sellers

-- Step 1: Add 'role' column if it doesn't exist
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'role'
    ) THEN
        ALTER TABLE users ADD COLUMN role VARCHAR(50) NOT NULL DEFAULT 'BUYER';
        RAISE NOTICE 'Added role column';
    ELSE
        RAISE NOTICE 'role column already exists';
    END IF;
END $$;

-- Step 2: Add 'employer_id' column if it doesn't exist (for employees)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'employer_id'
    ) THEN
        ALTER TABLE users ADD COLUMN employer_id BIGINT;
        ALTER TABLE users ADD CONSTRAINT fk_users_employer 
            FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE SET NULL;
        RAISE NOTICE 'Added employer_id column with foreign key';
    ELSE
        RAISE NOTICE 'employer_id column already exists';
    END IF;
END $$;

-- Step 3: Add 'employee_role' column if it doesn't exist (OWNER, MANAGER, STAFF)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'employee_role'
    ) THEN
        ALTER TABLE users ADD COLUMN employee_role VARCHAR(50);
        RAISE NOTICE 'Added employee_role column';
    ELSE
        RAISE NOTICE 'employee_role column already exists';
    END IF;
END $$;

-- Step 4: Update existing users to have BUYER role (if they don't have one)
UPDATE users 
SET role = 'BUYER' 
WHERE role IS NULL OR role = '';

-- Step 5: Verify the changes
SELECT 
    column_name, 
    data_type, 
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;

