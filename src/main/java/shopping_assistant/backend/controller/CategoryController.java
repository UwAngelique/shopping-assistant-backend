package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.Category;
import shopping_assistant.backend.service.CategoryService;

import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*") // allow frontend access
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    @PostMapping("/register")
    public ResponseEntity<?> registerCategory(@RequestBody Category category) {

        // Basic validation
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Category name is required"));
        }

        try {
            Category savedCategory = categoryService.registerCategory(category.getName().trim());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Category registered successfully",
                            "category", savedCategory
                    ));

        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}