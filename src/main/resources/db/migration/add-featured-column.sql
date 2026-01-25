-- Add featured column to products table
ALTER TABLE products ADD COLUMN IF NOT EXISTS featured BOOLEAN DEFAULT FALSE;

-- Update existing products to have featured = false if null
UPDATE products SET featured = FALSE WHERE featured IS NULL;
