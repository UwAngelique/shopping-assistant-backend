package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.PaymentSettings;
import shopping_assistant.backend.service.PaymentSettingsService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment-settings")
@CrossOrigin(origins = "*")
public class PaymentSettingsController {

    private final PaymentSettingsService paymentSettingsService;

    public PaymentSettingsController(PaymentSettingsService paymentSettingsService) {
        this.paymentSettingsService = paymentSettingsService;
    }

    // GET - Get all active payment settings (for public/checkout)
    @GetMapping("/active")
    public ResponseEntity<List<PaymentSettings>> getActivePaymentSettings() {
        List<PaymentSettings> settings = paymentSettingsService.getActivePaymentSettings();
        return ResponseEntity.ok(settings);
    }

    // GET - Get all payment settings (for admin)
    @GetMapping
    public ResponseEntity<List<PaymentSettings>> getAllPaymentSettings() {
        List<PaymentSettings> settings = paymentSettingsService.getAllPaymentSettings();
        return ResponseEntity.ok(settings);
    }

    // POST - Create or update payment setting
    @PostMapping
    public ResponseEntity<?> savePaymentSetting(@RequestBody PaymentSettingRequest request) {
        if (request.getPaymentMethod() == null || request.getPaymentMethod().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Payment method is required"));
        }

        try {
            PaymentSettings setting = paymentSettingsService.savePaymentSetting(
                    request.getPaymentMethod().trim(),
                    request.getPaymentValue(),
                    request.getDisplayName(),
                    request.getIsActive()
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Payment setting saved successfully",
                    "setting", setting
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to save payment setting: " + e.getMessage()));
        }
    }

    // DELETE - Delete payment setting
    @DeleteMapping("/{method}")
    public ResponseEntity<?> deletePaymentSetting(@PathVariable String method) {
        try {
            paymentSettingsService.deletePaymentSetting(method);
            return ResponseEntity.ok(Map.of("message", "Payment setting deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete payment setting: " + e.getMessage()));
        }
    }

    // Inner class for request body
    public static class PaymentSettingRequest {
        private String paymentMethod;
        private String paymentValue;
        private String displayName;
        private Boolean isActive;

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public String getPaymentValue() {
            return paymentValue;
        }

        public void setPaymentValue(String paymentValue) {
            this.paymentValue = paymentValue;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public Boolean getIsActive() {
            return isActive;
        }

        public void setIsActive(Boolean isActive) {
            this.isActive = isActive;
        }
    }
}
