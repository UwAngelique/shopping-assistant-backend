package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.OrderTransaction;
import shopping_assistant.backend.model.ReferralEarning;
import shopping_assistant.backend.model.User;
import shopping_assistant.backend.repository.ReferralEarningRepository;
import shopping_assistant.backend.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Referral logic (global):
 * 1. Sellers get a unique referral code (generated on first use).
 * 2. When a new user registers with ?ref=CODE (or referralCode in body), we set user.referredBy = referrer.
 * 3. When an order is marked PAID and the buyer has referredBy set, we create a ReferralEarning
 *    for the referrer: amount = order.totalAmount × (commission rate). The commission rate is
 *    a global setting (referral_commission_percent in site_settings), default 10%.
 * 4. Referrers view earnings and referred count via API.
 */
@Service
public class ReferralService {

    public static final String REFERRAL_COMMISSION_KEY = "referral_commission_percent";
    private static final double DEFAULT_COMMISSION_RATE = 0.10; // 10% if not set

    private final UserRepository userRepository;
    private final ReferralEarningRepository referralEarningRepository;
    private final SiteSettingsService siteSettingsService;
    private final Random random = new Random();

    public ReferralService(UserRepository userRepository, ReferralEarningRepository referralEarningRepository, SiteSettingsService siteSettingsService) {
        this.userRepository = userRepository;
        this.referralEarningRepository = referralEarningRepository;
        this.siteSettingsService = siteSettingsService;
    }

    /** Global commission rate (0.01 = 1%, 0.10 = 10%). Who sets it: admin via Site Settings. */
    public double getCommissionRate() {
        return siteSettingsService.getSettingValue(REFERRAL_COMMISSION_KEY)
                .map(s -> {
                    try {
                        double pct = Double.parseDouble(s.trim());
                        return Math.max(0, Math.min(100, pct)) / 100.0;
                    } catch (NumberFormatException e) {
                        return DEFAULT_COMMISSION_RATE;
                    }
                })
                .orElse(DEFAULT_COMMISSION_RATE);
    }

    /** Generate a unique referral code for a user (e.g. SHOP-A1B2C3). */
    public String getOrCreateReferralCode(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        User user = userOpt.get();
        if (user.getReferralCode() != null && !user.getReferralCode().isEmpty()) {
            return user.getReferralCode();
        }
        String code;
        do {
            code = "SHOP-" + randomAlphanumeric(6).toUpperCase();
        } while (userRepository.existsByReferralCode(code));
        user.setReferralCode(code);
        userRepository.save(user);
        return code;
    }

    /** When an order is marked PAID, if the buyer was referred, create a referral earning for the referrer. */
    public void recordEarningForOrder(OrderTransaction order) {
        if (order == null || order.getUser() == null) {
            return;
        }
        User buyer = order.getUser();
        User referrer = buyer.getReferredBy();
        if (referrer == null) {
            return;
        }
        if (!Boolean.TRUE.equals(order.getIsPaid()) || !"PAID".equals(order.getPaymentStatus())) {
            return;
        }
        if (referralEarningRepository.existsByOrderTransactionId(order.getId())) {
            return; // already recorded
        }
        double rate = getCommissionRate();
        double amount = order.getTotalAmount() == null ? 0 : order.getTotalAmount() * rate;
        if (amount <= 0) {
            return;
        }
        ReferralEarning earning = new ReferralEarning(referrer, buyer, order, amount);
        referralEarningRepository.save(earning);
    }

    public List<ReferralEarning> getEarningsByReferrer(Long referrerId) {
        return referralEarningRepository.findByReferrerIdOrderByCreatedAtDesc(referrerId);
    }

    public double getTotalEarnings(Long referrerId) {
        return referralEarningRepository.findByReferrerIdOrderByCreatedAtDesc(referrerId).stream()
                .mapToDouble(ReferralEarning::getAmount)
                .sum();
    }

    public long getReferredUserCount(Long referrerId) {
        return userRepository.findByReferredById(referrerId).size();
    }

    private String randomAlphanumeric(int length) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
