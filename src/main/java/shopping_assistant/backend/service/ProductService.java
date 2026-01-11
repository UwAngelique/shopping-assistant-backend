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

        // Get category if provided
        Category category = null;
        if (categoryId != null) {
            Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
            if (categoryOpt.isEmpty()) {
                throw new RuntimeException("Category with id " + categoryId + " not found");
            }
            category = categoryOpt.get();
        }

        Product product = new Product(name.trim(), description, price, quantity, category, imageUrl);
        return productRepository.save(product);
    }

    // Read
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Update
    public Product updateProduct(Long id, String name, String description, Double price, Integer quantity, Long categoryId, String imageUrl) {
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

