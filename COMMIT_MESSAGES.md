# Commit Messages

## Backend Commit Message

```
feat: Add category images, dynamic banners, and update order default status

- Add imageUrl field to Category model with database migration support
- Create Banner model, repository, service, and controller for dynamic slideshow management
- Add Banner CRUD endpoints: GET /api/banners, GET /api/banners/active, POST /api/banners, PUT /api/banners/{id}, DELETE /api/banners/{id}
- Change default order status from PENDING to OPEN in OrderTransaction model
- Update OrderService to create orders with OPEN status by default
- Add OPEN to valid order statuses list (OPEN, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
- Update CategoryService and CategoryController to handle imageUrl in create/update operations
- Add CategoryRequest inner class for proper request body handling

Database changes:
- Categories table: Added image_url column (VARCHAR 1000)
- Banners table: Auto-created with id, title, description, image_url, link_url, display_order, is_active columns
```

## Frontend Commit Message

```
feat: Add category images, dynamic banners, search/pagination, currency update, and UI improvements

Major Features:
- Replace USD ($) currency with RWF (Rwandan Franc) across all price displays
- Add category image support with display on homepage and category pages
- Implement dynamic banner management system with full CRUD operations
- Add search and pagination to product table with responsive design
- Update order status handling to support OPEN as default status
- Remove ApiStatusIndicator component, add console logging for backend status

Category Enhancements:
- Update CategoryCardAPI to display category images with fallback gradient
- Add image upload support in seller dashboard category form
- Display category images in category detail page hero section
- Update category table to show images with responsive layout

Banner System:
- Create banner management UI in seller dashboard with new "Banners" tab
- Add dynamic category linking in banner form (dropdown selection)
- Update HeroSlideshow to make banners fully clickable and navigate to linked categories
- Add banner image upload, preview, and management features
- Implement banner status toggle (active/inactive) functionality

Product Management:
- Fix product/stock update functionality with proper categoryId handling
- Add search functionality to product table (name, description, category, ID)
- Add pagination to product table (5, 10, 20, 50 items per page)
- Make product table responsive with hidden columns on small screens
- Add "None" option to category selection for clearing product category

Order Status:
- Update seller dashboard to support OPEN status in status dropdown
- Add OPEN status color styling (orange) in both seller and buyer dashboards
- Update buyer dashboard status icons and colors to include OPEN
- Update pending orders filter to include OPEN status

Currency Update:
- Replace all dollar sign ($) displays with RWF (Rwandan Franc) currency
- Update price displays in: product cards, cart, checkout, order confirmation, dashboards, reports
- Update all monetary values to use RWF format: RWF {amount.toFixed(2)}

UI/UX Improvements:
- Remove "Backend Connected" status indicator from homepage
- Add detailed console logging for backend connection status
- Update header navigation to show dynamic categories from database
- Make header search bar functional (redirects to /products?search=query)
- Improve responsive design across all tables
- Add proper error handling and image fallbacks

Header & Navigation:
- Update site-header to fetch and display categories dynamically
- Make search bar functional with form submission
- Update user dropdown to show dashboard/logout based on login status
```

## Alternative Short Commit Messages

### Backend (Short)
```
feat: Add category images, dynamic banners, and set order default to OPEN

- Add imageUrl to Category model
- Create Banner CRUD API endpoints
- Change default order status from PENDING to OPEN
```

### Frontend (Short)
```
feat: Add category images, dynamic banners, search/pagination, RWF currency, and UI updates

- Replace USD ($) with RWF currency across all price displays
- Display category images on homepage and category pages
- Add banner management with dynamic category linking
- Add search and pagination to product table
- Update order status to support OPEN
- Remove backend status indicator, add console logging
```

