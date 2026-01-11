# Quick Start: Fix Database and Insert Seller

## Problem
If you're seeing the error: `column "role" of relation "users" does not exist`, it means the database is missing the required columns.

## Solution

### Method 1: Quick Fix (Recommended - All-in-One)

Run this single SQL file which adds columns AND inserts a seller:

```bash
# Edit the seller details in quick-fix.sql first, then run:
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/quick-fix.sql
```

Or manually run in psql:

```sql
-- Copy and paste the contents of src/main/resources/db/quick-fix.sql
-- Make sure to EDIT the seller email, password, and name before running
```

### Method 2: Step by Step

**Step 1: Add Missing Columns**
```bash
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/migration/fix-users-table.sql
```

**Step 2: Insert Seller**
Edit `src/main/resources/db/insert-seller.sql` with your seller details, then:
```bash
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/insert-seller.sql
```

### Method 3: Manual SQL (Copy-Paste)

Connect to PostgreSQL and run these commands:

```sql
-- 1. Add missing columns
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(50);
UPDATE users SET role = 'BUYER' WHERE role IS NULL;
ALTER TABLE users ALTER COLUMN role SET NOT NULL;
ALTER TABLE users ALTER COLUMN role SET DEFAULT 'BUYER';

ALTER TABLE users ADD COLUMN IF NOT EXISTS employer_id BIGINT;
ALTER TABLE users ADD COLUMN IF NOT EXISTS employee_role VARCHAR(50);

-- Add foreign key if needed
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_users_employer'
    ) THEN
        ALTER TABLE users 
        ADD CONSTRAINT fk_users_employer 
        FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE SET NULL;
    END IF;
END $$;

-- 2. Insert seller (CHANGE THESE VALUES!)
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    'seller@example.com',    -- CHANGE: Your seller email
    'seller_password',        -- CHANGE: Your password
    'Seller Name',            -- CHANGE: Seller name
    '+1234567890',            -- Optional: Phone
    'Address',                -- Optional: Address
    'SELLER',                 -- MUST be 'SELLER'
    CURRENT_TIMESTAMP
);

-- 3. Verify
SELECT id, email, name, role FROM users WHERE role = 'SELLER';
```

### Method 4: Use PowerShell Script

```powershell
cd "C:\Angelique Uwibambe\shopping-assistant-backend"
.\run-migration.ps1
```

This script will:
1. Run the migration automatically
2. Ask if you want to insert a seller
3. Prompt for seller details interactively

## After Running Migration

1. **Restart your Spring Boot application** - This ensures Hibernate recognizes the new columns
2. **Login as seller** at `/login` using the email and password you inserted
3. **Access seller dashboard** at `/seller/dashboard`

## Seller Authorization

Once logged in as a seller, you have full admin access to:
- ✅ Manage categories (CRUD)
- ✅ Manage products (CRUD with images)
- ✅ View all orders
- ✅ Update order statuses
- ✅ Mark payments as paid/unpaid
- ✅ View reports (sales, products, payments)
- ✅ Add employees with varying authorization:
  - **OWNER**: Full access (can manage employees)
  - **MANAGER**: Full operations
  - **STAFF**: Basic operations

## Troubleshooting

**Error: "column role does not exist"**
→ Run the migration script first (Method 1, 2, or 3)

**Error: "relation users does not exist"**
→ Start your Spring Boot app first - it will create the table automatically

**Error: "duplicate key value violates unique constraint"**
→ Email already exists. Use a different email or delete the existing user first

**Still getting errors after migration?**
→ Restart your Spring Boot application to sync with database

