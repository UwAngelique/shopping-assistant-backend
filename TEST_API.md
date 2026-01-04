# Testing the Product API

## Prerequisites
1. Make sure PostgreSQL is running on `localhost:5432`
2. Database `shopping_db` exists (or will be created automatically)
3. Application is running on port `8080`

## Starting the Application

### Using Maven Wrapper (Windows):
```bash
.\mvnw.cmd spring-boot:run
```

### Using Maven directly:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Testing with cURL

### 1. Test Adding a Product (without category)
```bash
curl -X POST http://localhost:8080/api/products/add ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Laptop\",\"description\":\"High performance laptop\",\"price\":999.99,\"quantity\":50}"
```

### 2. Test Adding a Product (with category)
First, create a category (if you haven't already):
```bash
curl -X POST http://localhost:8080/api/categories/register ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Electronics\"}"
```

Then add a product with that category:
```bash
curl -X POST http://localhost:8080/api/products/add ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Smartphone\",\"description\":\"Latest model smartphone\",\"price\":699.99,\"quantity\":100,\"categoryId\":1}"
```

### 3. Test Validation - Missing Name
```bash
curl -X POST http://localhost:8080/api/products/add ^
  -H "Content-Type: application/json" ^
  -d "{\"description\":\"Test product\",\"price\":99.99,\"quantity\":10}"
```

### 4. Test Validation - Invalid Price
```bash
curl -X POST http://localhost:8080/api/products/add ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Test Product\",\"price\":-10,\"quantity\":10}"
```

### 5. Test Validation - Invalid Quantity
```bash
curl -X POST http://localhost:8080/api/products/add ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Test Product\",\"price\":99.99,\"quantity\":-5}"
```

## Testing with Postman

1. **Method**: POST
2. **URL**: `http://localhost:8080/api/products/add`
3. **Headers**: 
   - `Content-Type: application/json`
4. **Body** (raw JSON):
```json
{
  "name": "Laptop",
  "description": "High performance laptop",
  "price": 999.99,
  "quantity": 50,
  "categoryId": 1
}
```

## Expected Responses

### Success Response (201 Created):
```json
{
  "message": "Product added to stock successfully",
  "product": {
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
}
```

### Error Response (400 Bad Request):
```json
{
  "error": "Product name is required"
}
```

## Testing with PowerShell (Windows)

### Add Product:
```powershell
$body = @{
    name = "Laptop"
    description = "High performance laptop"
    price = 999.99
    quantity = 50
    categoryId = 1
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products/add" -Method Post -Body $body -ContentType "application/json"
```

## Verify Table Creation

After starting the application, check your PostgreSQL database:
```sql
SELECT * FROM products;
```

The table should be created automatically with columns:
- id (bigint, primary key)
- name (varchar, not null)
- description (varchar(1000))
- price (double precision, not null)
- quantity (integer, not null)
- category_id (bigint, foreign key to categories table)

