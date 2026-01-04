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

    public Product addProduct(String name, String description, Double price, Integer quantity, Long categoryId) {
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

        Product product = new Product(name.trim(), description, price, quantity, category);
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}

