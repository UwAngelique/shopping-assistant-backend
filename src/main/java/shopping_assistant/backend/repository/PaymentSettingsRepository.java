package shopping_assistant.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_assistant.backend.model.PaymentSettings;

import java.util.List;
import java.util.Optional;

public interface PaymentSettingsRepository extends JpaRepository<PaymentSettings, Long> {
    Optional<PaymentSettings> findByPaymentMethod(String paymentMethod);
    List<PaymentSettings> findByIsActiveTrue();
    boolean existsByPaymentMethod(String paymentMethod);
}
