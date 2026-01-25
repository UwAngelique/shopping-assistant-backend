package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.PaymentSettings;
import shopping_assistant.backend.repository.PaymentSettingsRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentSettingsService {

    private final PaymentSettingsRepository paymentSettingsRepository;

    public PaymentSettingsService(PaymentSettingsRepository paymentSettingsRepository) {
        this.paymentSettingsRepository = paymentSettingsRepository;
    }

    // Get all active payment settings
    public List<PaymentSettings> getActivePaymentSettings() {
        return paymentSettingsRepository.findByIsActiveTrue();
    }

    // Get all payment settings
    public List<PaymentSettings> getAllPaymentSettings() {
        return paymentSettingsRepository.findAll();
    }

    // Get payment setting by method
    public Optional<PaymentSettings> getPaymentSettingByMethod(String method) {
        return paymentSettingsRepository.findByPaymentMethod(method);
    }

    // Create or update payment setting
    public PaymentSettings savePaymentSetting(String paymentMethod, String paymentValue, String displayName, Boolean isActive) {
        Optional<PaymentSettings> existing = paymentSettingsRepository.findByPaymentMethod(paymentMethod);
        
        if (existing.isPresent()) {
            PaymentSettings setting = existing.get();
            setting.setPaymentValue(paymentValue);
            setting.setDisplayName(displayName);
            if (isActive != null) {
                setting.setIsActive(isActive);
            }
            return paymentSettingsRepository.save(setting);
        } else {
            PaymentSettings newSetting = new PaymentSettings(paymentMethod, paymentValue, displayName, isActive);
            return paymentSettingsRepository.save(newSetting);
        }
    }

    // Delete payment setting
    public void deletePaymentSetting(String paymentMethod) {
        Optional<PaymentSettings> setting = paymentSettingsRepository.findByPaymentMethod(paymentMethod);
        if (setting.isPresent()) {
            paymentSettingsRepository.delete(setting.get());
        }
    }
}
