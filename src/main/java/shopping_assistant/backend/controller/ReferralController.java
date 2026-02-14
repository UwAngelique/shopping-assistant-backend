package shopping_assistant.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.ReferralEarning;
import shopping_assistant.backend.service.ReferralService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/referral")
@CrossOrigin(origins = "*")
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {
        this.referralService = referralService;
    }

    /** Get or create the current user's referral code. Requires userId (e.g. from auth). */
    @GetMapping("/code")
    public ResponseEntity<?> getMyCode(@RequestParam Long userId) {
        try {
            String code = referralService.getOrCreateReferralCode(userId);
            return ResponseEntity.ok(Map.of("referralCode", code));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Get referral stats and earnings for the given user (referrer). */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats(@RequestParam Long userId) {
        try {
            String code = referralService.getOrCreateReferralCode(userId);
            double totalEarnings = referralService.getTotalEarnings(userId);
            long referredCount = referralService.getReferredUserCount(userId);
            double rate = referralService.getCommissionRate();
            String commissionRateDisplay = (int) Math.round(rate * 100) + "%";
            return ResponseEntity.ok(Map.of(
                    "referralCode", code,
                    "totalEarnings", totalEarnings,
                    "referredCount", referredCount,
                    "commissionRate", commissionRateDisplay
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Get list of earnings for the referrer. */
    @GetMapping("/earnings")
    public ResponseEntity<?> getEarnings(@RequestParam Long userId) {
        try {
            List<ReferralEarning> list = referralService.getEarningsByReferrer(userId);
            List<Map<String, Object>> items = list.stream().map(e -> Map.<String, Object>of(
                    "id", e.getId(),
                    "amount", e.getAmount(),
                    "status", e.getStatus(),
                    "referredUserEmail", e.getReferredUser() != null ? e.getReferredUser().getEmail() : "",
                    "orderNumber", e.getOrderTransaction() != null ? e.getOrderTransaction().getOrderNumber() : "",
                    "createdAt", e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""
            )).collect(Collectors.toList());
            return ResponseEntity.ok(Map.of("earnings", items));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
