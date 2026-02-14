package shopping_assistant.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_assistant.backend.model.User;

import java.util.Optional;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByReferralCode(String referralCode);
    boolean existsByEmail(String email);
    boolean existsByReferralCode(String referralCode);
    List<User> findByEmployerId(Long employerId); // Find all employees of a seller
    List<User> findByReferredById(Long referredById); // Users who signed up with this user's referral code
}

