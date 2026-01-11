# Banner Images Location and Usage

## Available Banner Images in Project

The hardcoded banner images are located in the `public` folder of your frontend project:

**Path:** `C:\Angelique Uwibambe\shopping-assistant\public\`

### Available Banner Image Files:

1. **`/modern-electronics-sale-banner-red-and-black.jpg`**
   - Used for: Electronics Sale Banner
   - Original hardcoded data reference

2. **`/fresh-food-packages-banner-red-theme.jpg`**
   - Used for: Food Packages Banner
   - Original hardcoded data reference

3. **`/luxury-car-rental-banner-red-and-black.jpg`**
   - Used for: Car Rental Banner
   - Original hardcoded data reference

## How to Use These Images in the Banner Management System

### Option 1: Use Direct Image URLs (Recommended)

When adding banners through the Seller Dashboard:

1. Go to **Seller Dashboard → Banners Tab**
2. Click **"Add Banner"**
3. In the **Image URL** field, enter the image path:
   - `/modern-electronics-sale-banner-red-and-black.jpg`
   - `/fresh-food-packages-banner-red-theme.jpg`
   - `/luxury-car-rental-banner-red-and-black.jpg`

**Note:** Since these images are in the `public` folder, you can reference them directly using paths starting with `/`.

### Option 2: Upload New Images

1. Place your banner image files in the `public` folder
2. Use the **File Upload** button in the banner form
3. Or enter the path directly in the Image URL field

## Sample Banner Data

Here's how the original hardcoded banners were configured:

### Banner 1: Electronics Sale
```json
{
  "title": "Summer Electronics Sale",
  "description": "Up to 50% off on selected electronics",
  "imageUrl": "/modern-electronics-sale-banner-red-and-black.jpg",
  "linkUrl": "/category/electronics",
  "order": 1,
  "isActive": true
}
```

### Banner 2: Food Packages
```json
{
  "title": "Fresh Food Packages",
  "description": "Customizable meal packages delivered to your door",
  "imageUrl": "/fresh-food-packages-banner-red-theme.jpg",
  "linkUrl": "/category/food-packages",
  "order": 2,
  "isActive": true
}
```

### Banner 3: Car Rental
```json
{
  "title": "Rent a Car Today",
  "description": "Affordable rates for all occasions",
  "imageUrl": "/luxury-car-rental-banner-red-and-black.jpg",
  "linkUrl": "/category/car-rentals",
  "order": 3,
  "isActive": true
}
```

## Quick Start Guide

1. **Access Banner Management:**
   - Log in as a Seller
   - Go to Seller Dashboard
   - Click on the "Banners" tab

2. **Add a Banner:**
   - Click "Add Banner"
   - Enter Title: "Summer Electronics Sale"
   - Enter Description: "Up to 50% off on selected electronics"
   - Enter Image URL: `/modern-electronics-sale-banner-red-and-black.jpg`
   - Enter Link URL: `/category/electronics` (optional)
   - Set Display Order: `1`
   - Check "Active" checkbox
   - Click "Add Banner"

3. **Repeat for other banners** using the paths listed above

## Image Location Reference

All banner images should be placed in the `public` folder:
- Frontend Path: `C:\Angelique Uwibambe\shopping-assistant\public\`
- URL Path: `/filename.jpg` (accessible via browser)

The images are already there, so you can use them immediately by entering their paths in the Image URL field when creating banners!

