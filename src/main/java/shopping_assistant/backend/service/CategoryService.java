package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.Category;
import shopping_assistant.backend.repository.CategoryRepository;
import shopping_assistant.backend.repository.ProductRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // Create
    public Category registerCategory(String name, String imageUrl) {
        if (categoryRepository.existsByName(name)) {
            throw new RuntimeException("Category already exists");
        }
        Category category = new Category(name, imageUrl);
        return categoryRepository.save(category);
    }

    // Read
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get categories that have at least one product
    public List<Category> getCategoriesWithProducts() {
        List<Category> allCategories = categoryRepository.findAll();
        return allCategories.stream()
                .filter(category -> {
                    List<shopping_assistant.backend.model.Product> products = productRepository.findByCategoryId(category.getId());
                    return products != null && !products.isEmpty();
                })
                .collect(Collectors.toList());
    }

    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // Update
    public Category updateCategory(Long id, String name, String imageUrl) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isEmpty()) {
            throw new RuntimeException("Category not found");
        }

        Category category = categoryOpt.get();
        
        // Check if another category with same name exists (excluding current)
        if (categoryRepository.existsByName(name) && !category.getName().equals(name)) {
            throw new RuntimeException("Category name already exists");
        }

        category.setName(name.trim());
        category.setImageUrl(imageUrl);
        return categoryRepository.save(category);
    }

    // Delete
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        categoryRepository.deleteById(id);
    }
}
