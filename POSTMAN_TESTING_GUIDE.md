# Testing Product API in Postman

## Step-by-Step Guide

### Prerequisites
1. Make sure your Spring Boot application is running on `http://localhost:8080`
2. Open Postman application

---

## Test 1: Add a Product (Without Category)

### Step 1: Create a New Request
1. Click **"New"** button in Postman
2. Select **"HTTP Request"**
3. Or click the **"+"** tab to create a new request

### Step 2: Configure the Request
1. **Method**: Select **POST** from the dropdown
2. **URL**: Enter `http://localhost:8080/api/products/add`
3. **Headers**: 
   - Click on the **"Headers"** tab
   - Add a new header:
     - **Key**: `Content-Type`
     - **Value**: `application/json`

### Step 3: Add Request Body
1. Click on the **"Body"** tab
2. Select **"raw"** radio button
3. From the dropdown on the right, select **"JSON"**
4. Paste this JSON in the body:
```json
{
  "name": "Laptop",
  "description": "High performance laptop with 16GB RAM",
  "price": 999.99,
  "quantity": 50
}
```

### Step 4: Send the Request
1. Click the **"Send"** button
2. You should see a response with status **201 Created**

### Expected Success Response:
```json
{
  "message": "Product added to stock successfully",
  "product": {
    "id": 1,
    "name": "Laptop",
    "description": "High performance laptop with 16GB RAM",
    "price": 999.99,
    "quantity": 50,
    "category": null
  }
}
```

---

## Test 2: Add a Product (With Category)

**Note**: First create a category using the category API, then use its ID.

### Request Configuration:
- **Method**: POST
- **URL**: `http://localhost:8080/api/products/add`
- **Headers**: 
  - `Content-Type: application/json`
- **Body** (raw JSON):
```json
{
  "name": "Smartphone",
  "description": "Latest model smartphone with 128GB storage",
  "price": 699.99,
  "quantity": 100,
  "categoryId": 1
}
```

### Expected Response:
```json
{
  "message": "Product added to stock successfully",
  "product": {
    "id": 2,
    "name": "Smartphone",
    "description": "Latest model smartphone with 128GB storage",
    "price": 699.99,
    "quantity": 100,
    "category": {
      "id": 1,
      "name": "Electronics"
    }
  }
}
```

---

## Test 3: Validation - Missing Name

### Request:
- **Method**: POST
- **URL**: `http://localhost:8080/api/products/add`
- **Headers**: `Content-Type: application/json`
- **Body**:
```json
{
  "description": "Test product",
  "price": 99.99,
  "quantity": 10
}
```

### Expected Error Response (400 Bad Request):
```json
{
  "error": "Product name is required"
}
```

---

## Test 4: Validation - Invalid Price

### Request:
- **Method**: POST
- **URL**: `http://localhost:8080/api/products/add`
- **Headers**: `Content-Type: application/json`
- **Body**:
```json
{
  "name": "Test Product",
  "price": -10,
  "quantity": 10
}
```

### Expected Error Response (400 Bad Request):
```json
{
  "error": "Price must be greater than 0"
}
```

---

## Test 5: Validation - Invalid Quantity

### Request:
- **Method**: POST
- **URL**: `http://localhost:8080/api/products/add`
- **Headers**: `Content-Type: application/json`
- **Body**:
```json
{
  "name": "Test Product",
  "price": 99.99,
  "quantity": -5
}
```

### Expected Error Response (400 Bad Request):
```json
{
  "error": "Quantity must be 0 or greater"
}
```

---

## Test 6: Invalid Category ID

### Request:
- **Method**: POST
- **URL**: `http://localhost:8080/api/products/add`
- **Headers**: `Content-Type: application/json`
- **Body**:
```json
{
  "name": "Test Product",
  "price": 99.99,
  "quantity": 10,
  "categoryId": 999
}
```

### Expected Error Response (400 Bad Request):
```json
{
  "error": "Category with id 999 not found"
}
```

---

## Quick Reference

### API Endpoint
```
POST http://localhost:8080/api/products/add
```

### Required Fields
- `name` (String) - Product name
- `price` (Number) - Must be greater than 0
- `quantity` (Integer) - Must be 0 or greater

### Optional Fields
- `description` (String) - Product description
- `categoryId` (Long) - ID of an existing category

### Response Codes
- **201 Created** - Product added successfully
- **400 Bad Request** - Validation error or invalid data

---

## Tips for Postman

1. **Save Requests**: Click "Save" to save your request for future use
2. **Create Collection**: Organize your requests in a collection called "Shopping Assistant API"
3. **Environment Variables**: Create an environment with variable `baseUrl = http://localhost:8080` to make it easier to switch between environments
4. **Test Scripts**: You can add test scripts in the "Tests" tab to automatically verify responses

---

## Visual Guide

```
┌─────────────────────────────────────────┐
│ POST  http://localhost:8080/api/...     │ ← Method & URL
├─────────────────────────────────────────┤
│ Headers                                  │
│ Content-Type: application/json           │ ← Header
├─────────────────────────────────────────┤
│ Body  ● raw  ○ form-data  ○ x-www...   │
│       ▼ JSON                             │ ← Select JSON
│ ┌─────────────────────────────────────┐ │
│ │ {                                    │ │
│ │   "name": "Laptop",                  │ │
│ │   "price": 999.99,                  │ │
│ │   "quantity": 50                    │ │
│ │ }                                    │ │
│ └─────────────────────────────────────┘ │
│                                          │
│                    [Send]                │ ← Click Send
└─────────────────────────────────────────┘
```

