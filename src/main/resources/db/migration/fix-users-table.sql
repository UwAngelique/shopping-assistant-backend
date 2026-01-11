-- Complete Migration Script: Fix users table structure
-- This script ensures all required columns exist in the users table
-- Run this ONCE to fix the database schema

-- Check current table structure
SELECT 'Current users table structure:' as info;
SELECT column_name, data_type, is_nullable, column_default
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;

-- Step 1: Add 'role' column if missing
-- Note: PostgreSQL doesn't support IF NOT EXISTS for ALTER TABLE ADD COLUMN directly
-- So we use DO block with exception handling
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'role'
    ) THEN
        ALTER TABLE users ADD COLUMN role VARCHAR(50);
        UPDATE users SET role = 'BUYER' WHERE role IS NULL;
        ALTER TABLE users ALTER COLUMN role SET NOT NULL;
        ALTER TABLE users ALTER COLUMN role SET DEFAULT 'BUYER';
        RAISE NOTICE '✓ Added role column with default BUYER';
    ELSE
        -- Update any NULL roles to BUYER
        UPDATE users SET role = 'BUYER' WHERE role IS NULL;
        -- Ensure NOT NULL constraint
        BEGIN
            ALTER TABLE users ALTER COLUMN role SET NOT NULL;
        EXCEPTION WHEN others THEN
            RAISE NOTICE 'role column constraint already set';
        END;
        RAISE NOTICE '✓ role column already exists, updated NULL values to BUYER';
    END IF;
EXCEPTION WHEN others THEN
    RAISE NOTICE 'Error adding role column: %', SQLERRM;
END $$;

-- Step 2: Add 'employer_id' column if missing (for employee relationship)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'employer_id'
    ) THEN
        ALTER TABLE users ADD COLUMN employer_id BIGINT;
        RAISE NOTICE '✓ Added employer_id column';
    ELSE
        RAISE NOTICE '✓ employer_id column already exists';
    END IF;
    
    -- Add foreign key constraint if it doesn't exist
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_users_employer' AND table_name = 'users'
    ) THEN
        BEGIN
            ALTER TABLE users 
            ADD CONSTRAINT fk_users_employer 
            FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE SET NULL;
            RAISE NOTICE '✓ Added foreign key constraint fk_users_employer';
        EXCEPTION WHEN others THEN
            RAISE NOTICE 'Could not add foreign key (may already exist or constraint issue): %', SQLERRM;
        END;
    ELSE
        RAISE NOTICE '✓ Foreign key constraint fk_users_employer already exists';
    END IF;
EXCEPTION WHEN others THEN
    RAISE NOTICE 'Error with employer_id column: %', SQLERRM;
END $$;

-- Step 3: Add 'employee_role' column if missing
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'employee_role'
    ) THEN
        ALTER TABLE users ADD COLUMN employee_role VARCHAR(50);
        RAISE NOTICE '✓ Added employee_role column';
    ELSE
        RAISE NOTICE '✓ employee_role column already exists';
    END IF;
EXCEPTION WHEN others THEN
    RAISE NOTICE 'Error adding employee_role column: %', SQLERRM;
END $$;

-- Step 4: Ensure 'created_at' column exists (should already exist, but just in case)
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'created_at'
    ) THEN
        ALTER TABLE users ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
        UPDATE users SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
        RAISE NOTICE '✓ Added created_at column';
    ELSE
        -- Update any NULL created_at values
        UPDATE users SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
        RAISE NOTICE '✓ created_at column already exists, updated NULL values';
    END IF;
EXCEPTION WHEN others THEN
    RAISE NOTICE 'Error with created_at column: %', SQLERRM;
END $$;

-- Step 5: Update any existing users without role to BUYER
UPDATE users SET role = 'BUYER' WHERE role IS NULL OR role = '';

-- Step 6: Verify final structure
SELECT 'Final users table structure:' as info;
SELECT 
    column_name, 
    data_type, 
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;

-- Show current users (sample)
SELECT 
    id, email, name, role, 
    CASE WHEN employer_id IS NOT NULL THEN 'Yes' ELSE 'No' END as is_employee,
    employee_role,
    created_at
FROM users
ORDER BY id
LIMIT 10;

