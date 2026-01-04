package shopping_assistant.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_assistant.backend.model.OrderTransaction;

import java.util.List;
import java.util.Optional;

public interface OrderTransactionRepository extends JpaRepository<OrderTransaction, Long> {
    List<OrderTransaction> findByUserId(Long userId);
    Optional<OrderTransaction> findByOrderNumber(String orderNumber);
}

