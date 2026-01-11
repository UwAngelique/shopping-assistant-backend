# Quick Setup Guide: Add Missing Columns and Insert Seller

## Step 1: Run Migration Script (Add Missing Columns)

Run this SQL script to add the missing columns to the users table:

### Option A: Using psql command line
```bash
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/migration/fix-users-table.sql
```

### Option B: Using PowerShell
```powershell
cd "C:\Angelique Uwibambe\shopping-assistant-backend"
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/migration/fix-users-table.sql
```

### Option C: Manual SQL Execution
Connect to your database and run the migration script manually:

```sql
-- Add role column
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(50) NOT NULL DEFAULT 'BUYER';
UPDATE users SET role = 'BUYER' WHERE role IS NULL;

-- Add employer_id column
ALTER TABLE users ADD COLUMN IF NOT EXISTS employer_id BIGINT;
ALTER TABLE users ADD CONSTRAINT IF NOT EXISTS fk_users_employer 
    FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE SET NULL;

-- Add employee_role column
ALTER TABLE users ADD COLUMN IF NOT EXISTS employee_role VARCHAR(50);

-- Verify
SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;
```

## Step 2: Insert Seller Account

After running the migration, insert a seller account:

### Quick Insert (Single Seller)
```sql
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    'seller@example.com',          -- Change to your seller email
    'seller_password_here',         -- Change to your desired password
    'Seller Full Name',              -- Change to seller name
    '+1234567890',                   -- Optional phone
    '123 Seller Street, City',       -- Optional address
    'SELLER',                         -- Must be 'SELLER' (uppercase)
    CURRENT_TIMESTAMP
);
```

### Using the SQL Script File
```bash
# After editing the insert-seller.sql file with your details:
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/insert-seller.sql
```

## Step 3: Verify Seller Was Created

```sql
SELECT id, email, name, role, phone, created_at 
FROM users 
WHERE role = 'SELLER'
ORDER BY created_at DESC;
```

## Step 4: Login as Seller

- Email: The email you inserted
- Password: The password you inserted
- After login, you'll be redirected to `/seller/dashboard`

## Important Notes

1. **Password Security**: Passwords are currently stored as plain text. For production, implement password hashing (bcrypt).
2. **Email Uniqueness**: Make sure the seller email is unique (not already in database).
3. **Role**: Must be exactly `'SELLER'` (uppercase, case-sensitive).

## Troubleshooting

### Error: "column role does not exist"
**Solution**: Run Step 1 (migration script) first to add the missing columns.

### Error: "duplicate key value violates unique constraint"
**Solution**: The email already exists. Use a different email or delete the existing user first.

### Error: "relation users does not exist"
**Solution**: The users table doesn't exist. Start your Spring Boot application first - it will create the table automatically with `ddl-auto=update`.

### Hibernate Still Shows Error After Migration
**Solution**: Restart your Spring Boot application. The `ddl-auto=update` setting should automatically sync the schema.

## Alternative: Let Hibernate Auto-Update

If you prefer, you can simply restart your Spring Boot application. With `spring.jpa.hibernate.ddl-auto=update` set in `application.properties`, Hibernate will automatically add the missing columns when the application starts.

Then you can insert the seller using the SQL in Step 2.

