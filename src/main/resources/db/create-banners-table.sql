-- Create banners table for dynamic slideshow management
-- This table stores banner information for the homepage slideshow

CREATE TABLE IF NOT EXISTS banners (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    image_url VARCHAR(1000),
    link_url VARCHAR(500),
    display_order INTEGER,
    is_active BOOLEAN DEFAULT TRUE
);

-- Insert sample banners (optional - for testing)
-- You can uncomment and modify these if needed
/*
INSERT INTO banners (title, description, image_url, link_url, display_order, is_active) VALUES
    ('Summer Electronics Sale', 'Up to 50% off on selected electronics', '/modern-electronics-sale-banner-red-and-black.jpg', '/category/electronics', 1, TRUE),
    ('Fresh Food Packages', 'Customizable meal packages delivered to your door', '/fresh-food-packages-banner-red-theme.jpg', '/category/food-packages', 2, TRUE),
    ('Rent a Car Today', 'Affordable rates for all occasions', '/luxury-car-rental-banner-red-and-black.jpg', '/category/car-rentals', 3, TRUE)
ON CONFLICT DO NOTHING;
*/

