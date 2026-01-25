# Commit Messages

## Backend Commit Message

```
feat: Add stock management and product sorting features

- Implement automatic stock addition when adding product with existing name
  - ProductService.addProduct() now checks for existing products by name (case-insensitive)
  - If product exists, adds quantity to existing stock instead of creating duplicate
  - Updates other product fields (description, image, price, featured) if provided

- Add dedicated stock addition endpoint
  - Add addStock() method in ProductService to add stock to existing products by ID
  - Add PUT /api/products/{id}/add-stock endpoint in ProductController
  - Validates quantity and prevents negative values

- Implement product sorting by ID ascending
  - Add findAllByOrderByIdAsc() method in ProductRepository
  - Update ProductService.getAllProducts() to return products sorted by ID ascending
  - Ensures consistent product display order in frontend

- Fix Product constructor usage
  - Update addProduct() to use correct Product constructor signature
  - Set featured field separately after object creation
```

## Frontend Commit Message

```
feat: Enhance product management, payment flow, and UI improvements

Product Management:
- Add "Add Stock" feature in seller dashboard
  - Add "Add Stock" button for each product in products table
  - Implement dialog with current stock, quantity input, and preview
  - Add addStockToProduct() API function
  - Display success message with updated stock quantity

- Update product table to display in ascending order (by ID)
  - Products now display from oldest to newest

- Change product price label from "$" to "RWF"
  - Update price input labels in seller and admin dashboards

Payment & Checkout Enhancements:
- Add QR code display on checkout page
  - Generate and display QR code when mobile money payment method is selected
  - Show USSD code with copy button
  - Display payment instructions before order placement
  - Auto-generate QR code based on selected payment method and order total

- Enhance order confirmation page
  - Improve QR code generation with better error handling
  - Add extensive logging for debugging payment flow
  - Wrap page in Suspense to fix hydration errors
  - Add fallback QR code generation with simpler options

- Replace order confirmation toast with SweetAlert
  - Install sweetalert2 package
  - Replace toast.success() with beautiful SweetAlert dialog
  - Show order number in success message
  - Add smooth animations and better UX

Bug Fixes:
- Fix hydration errors in seller dashboard and order confirmation
  - Wrap SellerSidebar in Suspense boundary in seller layout
  - Wrap OrderConfirmationPage in Suspense
  - Add loading fallbacks for better UX

- Improve error handling and logging
  - Add comprehensive console logging for payment flow debugging
  - Better error messages for payment setting issues
  - Enhanced QR code generation error handling
```
