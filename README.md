# Shopping Assistant Backend API Documentation

## Base URL
```
http://localhost:8080/api
```

## Table of Contents
1. [Category APIs](#category-apis)
2. [Product APIs](#product-apis)
3. [User APIs](#user-apis)
4. [Order APIs](#order-apis)
5. [Seller Setup](#seller-setup)
6. [Database Schema](#database-schema)
5. [Seller Setup](#seller-setup)
6. [Database Schema](#database-schema)

---

## Category APIs

### 1. Get All Categories
**GET** `/categories`

**Description:** Retrieve all categories

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/categories`
- Headers: None required

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Electronics"
  },
  {
    "id": 2,
    "name": "Clothing"
  }
]
```

**Postman Setup:**
- Method: `GET`
- URL: `http://localhost:8080/api/categories`
- Headers: `Content-Type: application/json`

---

### 2. Register Category
**POST** `/categories/register`

**Description:** Create a new category

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/categories/register`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "name": "Electronics"
}
```

**Response (201 Created):**
```json
{
  "message": "Category registered successfully",
  "category": {
    "id": 1,
    "name": "Electronics"
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "error": "Category name is required"
}
```
or
```json
{
  "error": "Category already exists"
}
```

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/categories/register`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "name": "Electronics"
}
```

---

## Product APIs

### 1. Get All Products
**GET** `/products`

**Description:** Retrieve all products

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/products`
- Headers: None required

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Laptop",
    "description": "High performance laptop",
    "price": 999.99,
    "quantity": 50,
    "category": {
      "id": 1,
      "name": "Electronics"
    }
  }
]
```

**Postman Setup:**
- Method: `GET`
- URL: `http://localhost:8080/api/products`
- Headers: `Content-Type: application/json`

---

### 2. Add Product
**POST** `/products/add`

**Description:** Add a new product to stock

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/products/add`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "name": "Laptop",
  "description": "High performance laptop with 16GB RAM",
  "price": 999.99,
  "quantity": 50,
  "categoryId": 1
}
```

**Note:** `categoryId` is optional. If not provided, product will be created without a category.

**Response (201 Created):**
```json
{
  "message": "Product added to stock successfully",
  "product": {
    "id": 1,
    "name": "Laptop",
    "description": "High performance laptop with 16GB RAM",
    "price": 999.99,
    "quantity": 50,
    "category": {
      "id": 1,
      "name": "Electronics"
    }
  }
}
```

**Error Responses (400 Bad Request):**
```json
{
  "error": "Product name is required"
}
```
```json
{
  "error": "Price must be greater than 0"
}
```
```json
{
  "error": "Quantity must be 0 or greater"
}
```
```json
{
  "error": "Category with id 999 not found"
}
```

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/products/add`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "name": "Laptop",
  "description": "High performance laptop",
  "price": 999.99,
  "quantity": 50,
  "categoryId": 1
}
```

**Example without category:**
```json
{
  "name": "Standalone Product",
  "description": "Product without category",
  "price": 29.99,
  "quantity": 100
}
```

---

## User APIs

### 1. Register User (Buyers Only)
**POST** `/users/register`

**Description:** Register a new **BUYER** account. Registration through the API is **ONLY for buyers**. Sellers must be added directly to the database via SQL query (see [Seller Setup Guide](../SELLER_SETUP.md)).

**Important:** 
- Registration automatically sets role to `BUYER`
- If `role` field is provided as `SELLER`, registration will be rejected
- Sellers are added via database insert (see `src/main/resources/db/insert-seller.sql`)

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/users/register`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "email": "buyer@example.com",
  "password": "password123",
  "name": "John Doe",
  "phone": "+1234567890",
  "address": "123 Main St, City, State"
}
```

**Note:** 
- `phone` and `address` are optional fields
- `role` field is optional and will default to `BUYER`
- If `role` is provided as `SELLER`, the request will be rejected with an error

**Response (201 Created):**
```json
{
  "message": "User registered successfully",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "phone": "+1234567890",
    "address": "123 Main St, City, State"
  }
}
```

**Error Responses (400 Bad Request):**
```json
{
  "error": "Email is required"
}
```
```json
{
  "error": "Password is required"
}
```
```json
{
  "error": "Name is required"
}
```
```json
{
  "error": "Email already exists"
}
```
```json
{
  "error": "Registration is only for buyers. Sellers are added by administrators via database."
}
```

**Note:** Attempting to register with `role: "SELLER"` will result in the last error above.

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/users/register`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "email": "john.doe@example.com",
  "password": "securepassword123",
  "name": "John Doe",
  "phone": "+1234567890",
  "address": "123 Main Street, New York, NY 10001"
}
```

---

### 2. Login User
**POST** `/users/login`

**Description:** Authenticate user and login

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/users/login`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "message": "Login successful",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "phone": "+1234567890",
    "address": "123 Main St, City, State"
  }
}
```

**Error Responses (401 Unauthorized):**
```json
{
  "error": "Invalid email or password"
}
```

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/users/login`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "email": "john.doe@example.com",
  "password": "securepassword123"
}
```

---

## Order APIs

### 1. Create Order
**POST** `/orders/create`

**Description:** Create a new order transaction

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/orders/create`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "userId": 1,
  "items": [
    {
      "productName": "Laptop",
      "price": 999.99,
      "quantity": 1
    },
    {
      "productName": "Mouse",
      "price": 29.99,
      "quantity": 2
    }
  ],
  "shippingAddress": "123 Main Street, New York, NY 10001",
  "phone": "+1234567890"
}
```

**Note:** `phone` is optional.

**Response (201 Created):**
```json
{
  "message": "Order created successfully",
  "order": {
    "id": 1,
    "orderNumber": "ORD-20241215-ABC12345",
    "totalAmount": 1059.97,
    "status": "CONFIRMED",
    "shippingAddress": "123 Main Street, New York, NY 10001",
    "phone": "+1234567890",
    "createdAt": "2024-12-15T10:30:00",
    "user": {
      "id": 1,
      "email": "user@example.com",
      "name": "John Doe"
    },
    "items": [
      {
        "id": 1,
        "productName": "Laptop",
        "price": 999.99,
        "quantity": 1,
        "subtotal": 999.99
      },
      {
        "id": 2,
        "productName": "Mouse",
        "price": 29.99,
        "quantity": 2,
        "subtotal": 59.98
      }
    ]
  }
}
```

**Error Responses (400 Bad Request):**
```json
{
  "error": "User ID is required"
}
```
```json
{
  "error": "Order items are required"
}
```
```json
{
  "error": "Shipping address is required"
}
```
```json
{
  "error": "User not found"
}
```

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/orders/create`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "userId": 1,
  "items": [
    {
      "productName": "Laptop",
      "price": 999.99,
      "quantity": 1
    },
    {
      "productName": "Wireless Mouse",
      "price": 29.99,
      "quantity": 2
    }
  ],
  "shippingAddress": "123 Main Street, New York, NY 10001",
  "phone": "+1234567890"
}
```

---

### 2. Get User Orders
**GET** `/orders/user/{userId}`

**Description:** Get all orders for a specific user

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/orders/user/1`
- Headers: None required

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "orderNumber": "ORD-20241215-ABC12345",
    "totalAmount": 1059.97,
    "status": "CONFIRMED",
    "shippingAddress": "123 Main Street, New York, NY 10001",
    "phone": "+1234567890",
    "createdAt": "2024-12-15T10:30:00",
    "user": {
      "id": 1,
      "email": "user@example.com",
      "name": "John Doe"
    },
    "items": [
      {
        "id": 1,
        "productName": "Laptop",
        "price": 999.99,
        "quantity": 1,
        "subtotal": 999.99
      }
    ]
  }
]
```

**Postman Setup:**
- Method: `GET`
- URL: `http://localhost:8080/api/orders/user/1`
- Headers: `Content-Type: application/json`

**Note:** Replace `1` with the actual user ID.

---

### 3. Get Order by Order Number
**GET** `/orders/{orderNumber}`

**Description:** Get order details by order number

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/orders/ORD-20241215-ABC12345`
- Headers: None required

**Response (200 OK):**
```json
{
  "id": 1,
  "orderNumber": "ORD-20241215-ABC12345",
  "totalAmount": 1059.97,
  "status": "CONFIRMED",
  "shippingAddress": "123 Main Street, New York, NY 10001",
  "phone": "+1234567890",
  "createdAt": "2024-12-15T10:30:00",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe"
  },
  "items": [
    {
      "id": 1,
      "productName": "Laptop",
      "price": 999.99,
      "quantity": 1,
      "subtotal": 999.99
    }
  ]
}
```

**Error Response (404 Not Found):**
```json
{
  "error": "Order not found"
}
```

**Postman Setup:**
- Method: `GET`
- URL: `http://localhost:8080/api/orders/ORD-20241215-ABC12345`
- Headers: `Content-Type: application/json`

**Note:** Replace `ORD-20241215-ABC12345` with the actual order number.

---

## Testing Workflow

### Complete Order Flow Example:

1. **Register a User:**
   ```
   POST /api/users/register
   ```
   Save the `user.id` from response

2. **Create a Category:**
   ```
   POST /api/categories/register
   ```
   Save the `category.id` from response

3. **Add Products:**
   ```
   POST /api/products/add
   ```
   Use the `category.id` from step 2

4. **Create an Order:**
   ```
   POST /api/orders/create
   ```
   Use the `user.id` from step 1 and product details

5. **View User Orders:**
   ```
   GET /api/orders/user/{userId}
   ```

6. **View Specific Order:**
   ```
   GET /api/orders/{orderNumber}
   ```

---

## Postman Collection Setup

### Environment Variables (Optional)
Create a Postman environment with:
- `base_url`: `http://localhost:8080/api`
- `user_id`: (set after registration)
- `category_id`: (set after creating category)
- `order_number`: (set after creating order)

### Example Request URLs:
- Categories: `{{base_url}}/categories`
- Products: `{{base_url}}/products`
- Users: `{{base_url}}/users`
- Orders: `{{base_url}}/orders`

---

## Status Codes

- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Authentication failed
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Seller Setup

**⚠️ Important:** Registration through the API is **ONLY for buyers**. Sellers must be added directly to the database via SQL query.

### Overview
- **Buyers**: Can register through the frontend/API (role: `BUYER`)
- **Sellers**: Must be added via database insert (role: `SELLER`)
- **Employees**: Added by sellers through the employee management system

### Why SQL Insert for Sellers?
- **Security**: Prevents unauthorized users from creating seller accounts
- **Control**: Only administrators can create seller accounts
- **Approval Process**: Allows for seller account verification before creation

### How to Add a Seller Account

#### Method 1: Direct SQL Insert

1. **Connect to PostgreSQL:**
```bash
psql -h localhost -U postgres -d shopping_db
```

2. **Execute SQL Insert:**
```sql
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    'seller@example.com',                    -- Email (must be unique)
    'seller_password',                        -- Password (plain text - hash in production)
    'Seller Full Name',                       -- Full name
    '+1234567890',                            -- Phone (optional, can be NULL)
    '123 Seller Street, City',                -- Address (optional, can be NULL)
    'SELLER',                                 -- Role MUST be 'SELLER' (uppercase)
    CURRENT_TIMESTAMP                         -- Auto timestamp
);
```

3. **Verify the seller was created:**
```sql
SELECT id, email, name, role, created_at 
FROM users 
WHERE role = 'SELLER'
ORDER BY created_at DESC;
```

#### Method 2: Using SQL Script File

Use the provided SQL script:
```bash
# From backend directory
psql -h localhost -U postgres -d shopping_db -f src/main/resources/db/insert-seller.sql
```

#### Example: Insert Multiple Sellers

```sql
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES 
    ('seller1@example.com', 'password1', 'Seller One', '+1234567891', 'Address 1', 'SELLER', CURRENT_TIMESTAMP),
    ('seller2@example.com', 'password2', 'Seller Two', '+1234567892', 'Address 2', 'SELLER', CURRENT_TIMESTAMP),
    ('seller3@example.com', 'password3', 'Seller Three', '+1234567893', 'Address 3', 'SELLER', CURRENT_TIMESTAMP);
```

### After Creating Seller Account

1. **Login**: Seller can login at `/api/users/login` with their email and password
2. **Redirect**: After login, seller is redirected to `/seller/dashboard`
3. **Operations**: Seller can perform all store operations:
   - Manage categories (CRUD)
   - Manage products (CRUD with images)
   - Manage orders (view all, update status, mark payment)
   - View reports (sales, products, payments)
   - Manage employees (add, update, delete)

### Important Notes

- **Password Security**: In production, implement password hashing (bcrypt) before inserting sellers
- **Required Fields**: `email` (unique), `password`, `name`, `role` (must be 'SELLER')
- **Optional Fields**: `phone`, `address`
- **Role**: Must be exactly `'SELLER'` (uppercase, case-sensitive)

### Troubleshooting

- **Error: "duplicate key value violates unique constraint"** → Email already exists, use different email
- **Error: "Registration is only for buyers"** → Trying to register as seller through API (expected - use SQL insert)
- **Cannot login after insert** → Check email/password match exactly, verify role is 'SELLER'

For detailed seller setup instructions, see [SELLER_SETUP.md](../SELLER_SETUP.md).

---

## Database Schema

The following tables are automatically created when you start the application. All tables use PostgreSQL as the database.

---

### 1. **users** Table
Stores user account information for authentication and user management.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier for each user |
| `email` | VARCHAR | NOT NULL, UNIQUE | User's email address (used for login) |
| `password` | VARCHAR | NOT NULL | User's password (plain text for development) |
| `name` | VARCHAR | NOT NULL | User's full name |
| `phone` | VARCHAR | NULL | User's phone number (optional) |
| `address` | VARCHAR | NULL | User's address (optional) |
| `created_at` | TIMESTAMP | NOT NULL | Timestamp when user account was created |

**Relationships:**
- One-to-Many: `users` → `order_transaction` (one user can have many orders)

**Example Data:**
```
id | email              | password   | name      | phone        | address              | created_at
---|--------------------|------------|-----------|--------------|----------------------|-------------------
1  | john@example.com   | pass123    | John Doe  | +1234567890  | 123 Main St, NY      | 2024-12-15 10:30:00
```

---

### 2. **categories** Table
Stores product categories for organizing products.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier for each category |
| `name` | VARCHAR | NOT NULL, UNIQUE | Category name (e.g., "Electronics", "Clothing") |

**Relationships:**
- One-to-Many: `categories` → `products` (one category can have many products)

**Example Data:**
```
id | name
---|------------
1  | Electronics
2  | Clothing
3  | Books
```

---

### 3. **products** Table
Stores product information and inventory.

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier for each product |
| `name` | VARCHAR | NOT NULL | Product name |
| `description` | VARCHAR(1000) | NULL | Product description (optional) |
| `price` | DOUBLE PRECISION | NOT NULL | Product price (must be > 0) |
| `quantity` | INTEGER | NOT NULL | Stock quantity (must be >= 0) |
| `category_id` | BIGINT | NULL, FOREIGN KEY | Reference to `categories.id` (optional) |

**Relationships:**
- Many-to-One: `products` → `categories` (many products can belong to one category)

**Example Data:**
```
id | name        | description           | price  | quantity | category_id
---|-------------|-----------------------|--------|----------|------------
1  | Laptop      | High performance      | 999.99 | 50       | 1
2  | Mouse       | Wireless mouse        | 29.99  | 100      | 1
3  | T-Shirt     | Cotton t-shirt        | 19.99  | 200      | 2
```

---

### 4. **order_transaction** Table
Stores order header information (main order record).

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier for each order |
| `user_id` | BIGINT | NOT NULL, FOREIGN KEY | Reference to `users.id` |
| `order_number` | VARCHAR | NOT NULL, UNIQUE | Auto-generated order number (format: ORD-YYYYMMDD-XXXXXXXX) |
| `total_amount` | DOUBLE PRECISION | NOT NULL | Total order amount (sum of all items) |
| `status` | VARCHAR | NOT NULL | Order status: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED |
| `shipping_address` | VARCHAR | NULL | Delivery address |
| `phone` | VARCHAR | NULL | Contact phone number for order |
| `created_at` | TIMESTAMP | NOT NULL | Timestamp when order was created |

**Relationships:**
- Many-to-One: `order_transaction` → `users` (many orders belong to one user)
- One-to-Many: `order_transaction` → `order_transaction_list` (one order has many items)

**Example Data:**
```
id | user_id | order_number        | total_amount | status   | shipping_address      | phone        | created_at
---|---------|---------------------|--------------|----------|-----------------------|--------------|-------------------
1  | 1       | ORD-20241215-ABC123 | 1059.97      | CONFIRMED| 123 Main St, NY       | +1234567890  | 2024-12-15 11:00:00
2  | 1       | ORD-20241215-XYZ789 | 49.98        | PENDING  | 456 Oak Ave, CA       | +1987654321  | 2024-12-15 12:00:00
```

---

### 5. **order_transaction_list** Table
Stores individual items within each order (order line items).

| Column Name | Data Type | Constraints | Description |
|------------|-----------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier for each order item |
| `order_transaction_id` | BIGINT | NOT NULL, FOREIGN KEY | Reference to `order_transaction.id` |
| `product_name` | VARCHAR | NOT NULL | Name of the product (snapshot at time of order) |
| `price` | DOUBLE PRECISION | NOT NULL | Unit price of the product at time of order |
| `quantity` | INTEGER | NOT NULL | Quantity ordered |
| `subtotal` | DOUBLE PRECISION | NOT NULL | Calculated: price × quantity |

**Relationships:**
- Many-to-One: `order_transaction_list` → `order_transaction` (many items belong to one order)

**Example Data:**
```
id | order_transaction_id | product_name | price  | quantity | subtotal
---|----------------------|--------------|--------|----------|----------
1  | 1                    | Laptop       | 999.99 | 1        | 999.99
2  | 1                    | Mouse        | 29.99  | 2        | 59.98
3  | 2                    | Mouse        | 29.99  | 1        | 29.99
4  | 2                    | T-Shirt      | 19.99  | 1        | 19.99
```

---

### Database Relationships Diagram

```
┌─────────────┐
│    users    │
│─────────────│
│ id (PK)     │
│ email       │
│ password    │
│ name        │
│ phone       │
│ address     │
│ created_at  │
└──────┬──────┘
       │
       │ 1:N
       │
       ▼
┌──────────────────────┐
│ order_transaction    │
│──────────────────────│
│ id (PK)              │
│ user_id (FK) ────────┼──┐
│ order_number         │  │
│ total_amount         │  │
│ status               │  │
│ shipping_address     │  │
│ phone                │  │
│ created_at           │  │
└──────┬───────────────┘  │
       │                   │
       │ 1:N               │ References users.id
       │                   │
       ▼                   │
┌──────────────────────┐  │
│ order_transaction_   │  │
│      list            │  │
│──────────────────────│  │
│ id (PK)              │  │
│ order_transaction_id │◄─┘
│      (FK) ───────────┼──┐
│ product_name         │  │
│ price                │  │
│ quantity             │  │
│ subtotal             │  │
└──────────────────────┘  │
                          │ References order_transaction.id

┌─────────────┐
│ categories  │
│─────────────│
│ id (PK)     │
│ name        │
└──────┬──────┘
       │
       │ 1:N
       │
       ▼
┌─────────────┐
│  products   │
│─────────────│
│ id (PK)     │
│ name        │
│ description │
│ price       │
│ quantity    │
│ category_id │◄─────┐
│    (FK) ────┼──────┘
└─────────────┘       References categories.id
```

---

### Table Summary

| Table Name | Primary Purpose | Records Example |
|------------|----------------|-----------------|
| `users` | Store user accounts | User login credentials and profile |
| `categories` | Organize products | Product categories (Electronics, Clothing, etc.) |
| `products` | Product catalog | All available products with inventory |
| `order_transaction` | Order headers | One record per order placed |
| `order_transaction_list` | Order line items | Individual products in each order |

---

### Auto-Generated Fields

- **`id` fields**: All tables have auto-incrementing primary keys
- **`created_at`**: Automatically set to current timestamp on creation
- **`order_number`**: Auto-generated in format `ORD-YYYYMMDD-XXXXXXXX` (e.g., ORD-20241215-ABC12345)
- **`subtotal`**: Auto-calculated as `price × quantity` in `order_transaction_list`

---

### Constraints & Validation

1. **Foreign Keys:**
   - `products.category_id` → `categories.id` (can be NULL)
   - `order_transaction.user_id` → `users.id` (required)
   - `order_transaction_list.order_transaction_id` → `order_transaction.id` (required)

2. **Unique Constraints:**
   - `users.email` must be unique
   - `categories.name` must be unique
   - `order_transaction.order_number` must be unique

3. **Not Null Constraints:**
   - All primary keys are required
   - User: email, password, name
   - Category: name
   - Product: name, price, quantity
   - Order: user_id, order_number, total_amount, status

---

## Notes

- All endpoints support CORS (`@CrossOrigin(origins = "*")`)
- Password is stored in plain text (for development only - use encryption in production)
- Order numbers are auto-generated in format: `ORD-YYYYMMDD-XXXXXXXX`
- Order status can be: `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`

---

## Quick Test Script

### Using cURL (Windows PowerShell):

```powershell
# 1. Register User
$body = @{
    email = "test@example.com"
    password = "password123"
    name = "Test User"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -Body $body -ContentType "application/json"

# 2. Create Category
$body = @{
    name = "Electronics"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/categories/register" -Method Post -Body $body -ContentType "application/json"

# 3. Add Product
$body = @{
    name = "Laptop"
    description = "High performance laptop"
    price = 999.99
    quantity = 50
    categoryId = 1
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products/add" -Method Post -Body $body -ContentType "application/json"

# 4. Create Order
$body = @{
    userId = 1
    items = @(
        @{
            productName = "Laptop"
            price = 999.99
            quantity = 1
        }
    )
    shippingAddress = "123 Main St, City, State"
    phone = "+1234567890"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/orders/create" -Method Post -Body $body -ContentType "application/json"
```

---

## Support

For issues or questions, check:
- Backend logs in console
- Database connection in `application.properties`
- Ensure PostgreSQL is running on port 5432

