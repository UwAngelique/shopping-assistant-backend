package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.Category;
import shopping_assistant.backend.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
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
