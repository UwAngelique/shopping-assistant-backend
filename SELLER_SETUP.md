# Seller Account Setup Guide

## Overview
Registration through the frontend is **only for buyers**. Sellers must be added directly to the database via SQL query.

**Important:** Sellers are administrators of their own store. Once a seller account is created, they have full access to manage their store operations.

## Why SQL Insert for Sellers?
- **Security**: Prevents unauthorized users from creating seller accounts
- **Control**: Only administrators can create seller accounts
- **Approval Process**: Allows for seller account verification before creation

## Seller Authorization Levels

Sellers have full administrative access to their store:
- **Categories**: Full CRUD operations (Create, Read, Update, Delete)
- **Products**: Full CRUD operations with image upload
- **Orders**: View all orders, update statuses, mark payments
- **Reports**: Access to sales, product, and payment statistics
- **Employees**: Can add employees with varying authorization levels:
  - **OWNER**: Full access (can manage employees)
  - **MANAGER**: Full operations access
  - **STAFF**: Basic operations access

## How to Add a Seller Account

### Option 1: Direct SQL Insert (Recommended for Development)

1. Connect to your PostgreSQL database:
```bash
psql -h localhost -U postgres -d shopping_db
```

2. Execute the SQL insert statement:
```sql
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    'seller@example.com',                    -- Email (must be unique)
    'seller_password',                       -- Password (plain text for now)
    'Seller Full Name',                      -- Full name
    '+1234567890',                           -- Phone (optional, can be NULL)
    '123 Seller Street, City',               -- Address (optional, can be NULL)
    'SELLER',                                -- Role MUST be 'SELLER'
    CURRENT_TIMESTAMP                        -- Auto timestamp
);
```

3. Verify the seller was created:
```sql
SELECT id, email, name, role, created_at 
FROM users 
WHERE role = 'SELLER'
ORDER BY created_at DESC;
```

### Option 2: Using the SQL Script File

Use the provided SQL script file:
```bash
# Navigate to backend directory
cd shopping-assistant-backend

# Execute the SQL script (adjust path as needed)
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/insert-seller.sql
```

### Example: Insert Multiple Sellers

```sql
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES 
    ('seller1@example.com', 'password1', 'Seller One', '+1234567891', 'Address 1', 'SELLER', CURRENT_TIMESTAMP),
    ('seller2@example.com', 'password2', 'Seller Two', '+1234567892', 'Address 2', 'SELLER', CURRENT_TIMESTAMP),
    ('seller3@example.com', 'password3', 'Seller Three', '+1234567893', 'Address 3', 'SELLER', CURRENT_TIMESTAMP);
```

## Important Notes

### Password Security
- **Development**: Passwords are stored as plain text (as per current implementation)
- **Production**: You should implement password hashing (bcrypt) before inserting sellers
- **Recommended**: Update the backend to hash passwords, then hash before inserting

### Required Fields
- `email`: Must be unique (UNIQUE constraint)
- `password`: Required (no constraints, but should be hashed)
- `name`: Required
- `role`: Must be exactly `'SELLER'` (uppercase)

### Optional Fields
- `phone`: Can be NULL
- `address`: Can be NULL
- `created_at`: Auto-generated if not provided (uses CURRENT_TIMESTAMP)

### After Creating Seller Account

1. **Login**: The seller can now login using their email and password at `/login`
2. **Redirect**: After login, sellers are automatically redirected to `/seller/dashboard`
3. **Manage Employees**: Sellers can add employees through the dashboard
4. **Operations**: Sellers can perform all store operations (categories, products, orders, reports)

## Verification Checklist

After inserting a seller, verify:
- [ ] Email is unique (no duplicate)
- [ ] Role is exactly 'SELLER' (case-sensitive)
- [ ] Can login with email and password
- [ ] Redirected to seller dashboard after login
- [ ] Can access all seller features (categories, products, orders, reports)
- [ ] Can add employees (if owner)

## Troubleshooting

### Error: "duplicate key value violates unique constraint"
- **Cause**: Email already exists
- **Solution**: Use a different email address

### Error: "Registration is only for buyers"
- **Cause**: Trying to register as seller through frontend
- **Solution**: Use SQL insert instead (this is expected behavior)

### Cannot Login After Insert
- **Check**: Email and password match exactly (case-sensitive)
- **Check**: Role is 'SELLER' (not 'seller' or 'SELLEr')
- **Check**: User exists in database: `SELECT * FROM users WHERE email = 'seller@example.com';`

## Future Enhancements

Consider implementing:
1. **Admin Panel**: Web-based interface for administrators to add sellers
2. **Password Hashing**: Implement bcrypt for password security
3. **Approval Workflow**: Seller registration request → Admin approval → Account creation
4. **Email Verification**: Send verification email to seller
5. **Account Status**: Add `is_active` field to enable/disable seller accounts

