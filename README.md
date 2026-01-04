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

### 1. Register User
**POST** `/users/register`

**Description:** Register a new user account

**Request:**
- Method: `POST`
- URL: `http://localhost:8080/api/users/register`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "email": "user@example.com",
  "password": "password123",
  "name": "John Doe",
  "phone": "+1234567890",
  "address": "123 Main St, City, State"
}
```

**Note:** `phone` and `address` are optional fields.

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

## Database Tables

The following tables are automatically created:

1. **users** - User accounts
2. **categories** - Product categories
3. **products** - Product inventory
4. **order_transaction** - Order headers
5. **order_transaction_list** - Order items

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

