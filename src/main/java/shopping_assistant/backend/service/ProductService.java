package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.Category;
import shopping_assistant.backend.model.Product;
import shopping_assistant.backend.repository.CategoryRepository;
import shopping_assistant.backend.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Create
    public Product addProduct(String name, String description, Double price, Integer quantity, Long categoryId) {
        return addProduct(name, description, price, quantity, categoryId, null);
    }

    public Product addProduct(String name, String description, Double price, Integer quantity, Long categoryId, String imageUrl) {
        return addProduct(name, description, price, quantity, categoryId, imageUrl, false);
    }

    public Product addProduct(String name, String description, Double price, Integer quantity, Long categoryId, String imageUrl, Boolean featured) {
        // Validate price
        if (price == null || price <= 0) {
            throw new RuntimeException("Price must be greater than 0");
        }

        // Validate quantity
        if (quantity == null || quantity < 0) {
            throw new RuntimeException("Quantity must be 0 or greater");
        }

        // Validate name
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Product name is required");
        }

        // Check if product with same name already exists (case-insensitive)
        List<Product> existingProducts = productRepository.findByNameIgnoreCase(name.trim());
        if (!existingProducts.isEmpty()) {
            // Product exists - add to existing stock instead of creating new product
            Product existingProduct = existingProducts.get(0);
            int currentQuantity = existingProduct.getQuantity();
            int newQuantity = currentQuantity + quantity;
            existingProduct.setQuantity(newQuantity);
            
            // Update other fields if provided and different
            if (description != null && !description.trim().isEmpty()) {
                existingProduct.setDescription(description);
            }
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                existingProduct.setImageUrl(imageUrl);
            }
            if (featured != null) {
                existingProduct.setFeatured(featured);
            }
            // Update price if provided (use new price)
            existingProduct.setPrice(price);
            
            // Update category if provided
            if (categoryId != null) {
                Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
                if (categoryOpt.isPresent()) {
                    existingProduct.setCategory(categoryOpt.get());
                }
            }
            
            return productRepository.save(existingProduct);
        }

        // Get category if provided
        Category category = null;
        if (categoryId != null) {
            Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
            if (categoryOpt.isEmpty()) {
                throw new RuntimeException("Category with id " + categoryId + " not found");
            }
            category = categoryOpt.get();
        }

        // Create new product if it doesn't exist
        Product product = new Product(name.trim(), description, price, quantity, category, imageUrl);
        product.setFeatured(featured != null ? featured : false);
        return productRepository.save(product);
    }
    
    // Add stock to existing product
    public Product addStock(Long productId, Integer quantityToAdd) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found");
        }
        
        if (quantityToAdd == null || quantityToAdd < 0) {
            throw new RuntimeException("Quantity to add must be 0 or greater");
        }
        
        Product product = productOpt.get();
        int currentQuantity = product.getQuantity();
        product.setQuantity(currentQuantity + quantityToAdd);
        
        return productRepository.save(product);
    }

    // Read
    public List<Product> getAllProducts() {
        return productRepository.findAllByOrderByIdAsc();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Get featured products
    public List<Product> getFeaturedProducts() {
        return productRepository.findByFeaturedTrue();
    }

    // Get products by category
    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    // Update
    public Product updateProduct(Long id, String name, String description, Double price, Integer quantity, Long categoryId, String imageUrl) {
        return updateProduct(id, name, description, price, quantity, categoryId, imageUrl, null);
    }

    public Product updateProduct(Long id, String name, String description, Double price, Integer quantity, Long categoryId, String imageUrl, Boolean featured) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found");
        }

        Product product = productOpt.get();

        // Validate price
        if (price != null && price <= 0) {
            throw new RuntimeException("Price must be greater than 0");
        }

        // Validate quantity
        if (quantity != null && quantity < 0) {
            throw new RuntimeException("Quantity must be 0 or greater");
        }

        // Update fields if provided
        if (name != null && !name.trim().isEmpty()) {
            product.setName(name.trim());
        }

        if (description != null) {
            product.setDescription(description);
        }

        if (price != null) {
            product.setPrice(price);
        }

        if (quantity != null) {
            product.setQuantity(quantity);
        }

        if (imageUrl != null) {
            product.setImageUrl(imageUrl);
        }

        if (featured != null) {
            product.setFeatured(featured);
        }

        // Update category if provided, or clear if null
        if (categoryId != null) {
            Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
            if (categoryOpt.isEmpty()) {
                throw new RuntimeException("Category with id " + categoryId + " not found");
            }
            product.setCategory(categoryOpt.get());
        } else {
            // If categoryId is explicitly null, clear the category
            product.setCategory(null);
        }

        return productRepository.save(product);
    }

    // Delete
    public void deleteProduct(Long id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }
}

