package shopping_assistant.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_assistant.backend.model.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByName(String name);
    List<Product> findByFeaturedTrue();
    List<Product> findByCategoryId(Long categoryId);
    List<Product> findByNameIgnoreCase(String name);
    List<Product> findAllByOrderByIdAsc();
}

