package shopping_assistant.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_assistant.backend.model.ReferralEarning;

import java.util.List;

public interface ReferralEarningRepository extends JpaRepository<ReferralEarning, Long> {
    List<ReferralEarning> findByReferrerIdOrderByCreatedAtDesc(Long referrerId);
    boolean existsByOrderTransactionId(Long orderTransactionId);
}
