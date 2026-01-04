# PowerShell script to test the Product API
# Make sure the application is running on http://localhost:8080

Write-Host "Testing Product API..." -ForegroundColor Green
Write-Host ""

# Test 1: Add a product without category
Write-Host "Test 1: Adding product without category" -ForegroundColor Yellow
$body1 = @{
    name = "Laptop"
    description = "High performance laptop"
    price = 999.99
    quantity = 50
} | ConvertTo-Json

try {
    $response1 = Invoke-RestMethod -Uri "http://localhost:8080/api/products/add" -Method Post -Body $body1 -ContentType "application/json"
    Write-Host "SUCCESS:" -ForegroundColor Green
    $response1 | ConvertTo-Json -Depth 5
} catch {
    Write-Host "ERROR:" -ForegroundColor Red
    Write-Host $_.Exception.Message
}
Write-Host ""

# Test 2: Add a product with category (assuming category with id=1 exists)
Write-Host "Test 2: Adding product with category" -ForegroundColor Yellow
$body2 = @{
    name = "Smartphone"
    description = "Latest model smartphone"
    price = 699.99
    quantity = 100
    categoryId = 1
} | ConvertTo-Json

try {
    $response2 = Invoke-RestMethod -Uri "http://localhost:8080/api/products/add" -Method Post -Body $body2 -ContentType "application/json"
    Write-Host "SUCCESS:" -ForegroundColor Green
    $response2 | ConvertTo-Json -Depth 5
} catch {
    Write-Host "ERROR:" -ForegroundColor Red
    Write-Host $_.Exception.Message
}
Write-Host ""

# Test 3: Test validation - missing name
Write-Host "Test 3: Testing validation (missing name)" -ForegroundColor Yellow
$body3 = @{
    description = "Test product"
    price = 99.99
    quantity = 10
} | ConvertTo-Json

try {
    $response3 = Invoke-RestMethod -Uri "http://localhost:8080/api/products/add" -Method Post -Body $body3 -ContentType "application/json"
    Write-Host "SUCCESS:" -ForegroundColor Green
    $response3 | ConvertTo-Json
} catch {
    Write-Host "EXPECTED ERROR:" -ForegroundColor Yellow
    $errorResponse = $_.ErrorDetails.Message | ConvertFrom-Json
    Write-Host $errorResponse.error -ForegroundColor Red
}
Write-Host ""

# Test 4: Test validation - invalid price
Write-Host "Test 4: Testing validation (invalid price)" -ForegroundColor Yellow
$body4 = @{
    name = "Test Product"
    price = -10
    quantity = 10
} | ConvertTo-Json

try {
    $response4 = Invoke-RestMethod -Uri "http://localhost:8080/api/products/add" -Method Post -Body $body4 -ContentType "application/json"
    Write-Host "SUCCESS:" -ForegroundColor Green
    $response4 | ConvertTo-Json
} catch {
    Write-Host "EXPECTED ERROR:" -ForegroundColor Yellow
    $errorResponse = $_.ErrorDetails.Message | ConvertFrom-Json
    Write-Host $errorResponse.error -ForegroundColor Red
}
Write-Host ""

Write-Host "Testing complete!" -ForegroundColor Green

