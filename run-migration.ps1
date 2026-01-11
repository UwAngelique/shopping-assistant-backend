# PowerShell Script to Run Migration and Insert Seller
# Run this script from the backend directory

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Shopping Assistant - Database Migration" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if psql is available
try {
    $psqlVersion = psql --version 2>&1
    Write-Host "✓ PostgreSQL client found" -ForegroundColor Green
} catch {
    Write-Host "✗ PostgreSQL client (psql) not found. Please install PostgreSQL client tools." -ForegroundColor Red
    exit 1
}

# Database connection details
$dbHost = "localhost"
$dbName = "shopping_db"
$dbUser = "postgres"

Write-Host "Database: $dbName" -ForegroundColor Yellow
Write-Host "User: $dbUser" -ForegroundColor Yellow
Write-Host ""

# Step 1: Run migration
Write-Host "Step 1: Running migration to add missing columns..." -ForegroundColor Yellow
$migrationScript = "src/main/resources/db/migration/fix-users-table.sql"

if (Test-Path $migrationScript) {
    Write-Host "Running: $migrationScript" -ForegroundColor Gray
    psql -h $dbHost -U $dbUser -d $dbName -f $migrationScript
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Migration completed successfully" -ForegroundColor Green
    } else {
        Write-Host "✗ Migration failed. Please check the error messages above." -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "✗ Migration script not found: $migrationScript" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 2: Insert seller (optional - comment out if you want to do this manually)
Write-Host "Step 2: Insert seller account..." -ForegroundColor Yellow
Write-Host "Would you like to insert a seller account now? (Y/N)" -ForegroundColor Cyan
$response = Read-Host

if ($response -eq "Y" -or $response -eq "y") {
    Write-Host "Enter seller email:" -ForegroundColor Cyan
    $sellerEmail = Read-Host
    
    Write-Host "Enter seller password:" -ForegroundColor Cyan
    $sellerPassword = Read-Host
    
    Write-Host "Enter seller name:" -ForegroundColor Cyan
    $sellerName = Read-Host
    
    Write-Host "Enter seller phone (optional, press Enter to skip):" -ForegroundColor Cyan
    $sellerPhone = Read-Host
    
    Write-Host "Enter seller address (optional, press Enter to skip):" -ForegroundColor Cyan
    $sellerAddress = Read-Host
    
    # Escape single quotes for SQL
    $sellerEmail = $sellerEmail.Replace("'", "''")
    $sellerPassword = $sellerPassword.Replace("'", "''")
    $sellerName = $sellerName.Replace("'", "''")
    $sellerPhone = $sellerPhone.Replace("'", "''")
    $sellerAddress = $sellerAddress.Replace("'", "''")
    
    $phoneClause = if ($sellerPhone) { "'$sellerPhone'" } else { "NULL" }
    $addressClause = if ($sellerAddress) { "'$sellerAddress'" } else { "NULL" }
    
    $insertSQL = @"
INSERT INTO users (email, password, name, phone, address, role, created_at)
VALUES (
    '$sellerEmail',
    '$sellerPassword',
    '$sellerName',
    $phoneClause,
    $addressClause,
    'SELLER',
    CURRENT_TIMESTAMP
)
ON CONFLICT (email) DO NOTHING;
"@
    
    # Execute insert
    $insertSQL | psql -h $dbHost -U $dbUser -d $dbName
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Seller account inserted successfully" -ForegroundColor Green
    } else {
        Write-Host "✗ Failed to insert seller account. Please check the error messages above." -ForegroundColor Red
    }
} else {
    Write-Host "Skipping seller insert. You can insert manually using the SQL in insert-seller.sql" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Migration Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan

