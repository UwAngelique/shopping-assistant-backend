package shopping_assistant.backend.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import shopping_assistant.backend.model.SiteSettings;
import shopping_assistant.backend.model.PaymentSettings;
import shopping_assistant.backend.repository.SiteSettingsRepository;
import shopping_assistant.backend.repository.PaymentSettingsRepository;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private SiteSettingsRepository siteSettingsRepository;

    @Autowired
    private PaymentSettingsRepository paymentSettingsRepository;

    @PostConstruct
    public void initializeSiteSettings() {
        try {
            // Default settings to create if they don't exist
            List<SiteSettings> defaultSettings = Arrays.asList(
                new SiteSettings("about_us", 
                    "Your one-stop shop for electronics, kids kits, car rentals, and fresh food packages. Quality products with exceptional service.", 
                    true),
                new SiteSettings("contact_email", "support@shoppingassistant.com", true),
                new SiteSettings("contact_phone", "", true),
                new SiteSettings("contact_address", "", true),
                new SiteSettings("facebook_url", "", true),
                new SiteSettings("twitter_url", "", true),
                new SiteSettings("instagram_url", "", true),
                new SiteSettings("show_about_us", "true", true),
                new SiteSettings("show_contact_us", "true", true),
                new SiteSettings("show_connect_with_us", "true", true),
                new SiteSettings("referral_commission_percent", "10", true)
            );

            // Check and create each setting if it doesn't exist
            int created = 0;
            for (SiteSettings setting : defaultSettings) {
                siteSettingsRepository.findBySettingKey(setting.getSettingKey())
                    .orElseGet(() -> {
                        // Setting doesn't exist, create it
                        logger.info("Creating default site setting: {}", setting.getSettingKey());
                        return siteSettingsRepository.save(setting);
                    });
            }
            logger.info("Site settings initialization completed");
        } catch (Exception e) {
            logger.error("Error initializing site settings. The table may not exist yet. " +
                    "Hibernate will create it automatically, or you can run the migration SQL manually.", e);
            // Don't throw - let the application continue. Hibernate will create the table.
        }

        // Initialize payment settings
        try {
            List<PaymentSettings> defaultPaymentSettings = Arrays.asList(
                new PaymentSettings("ON_DELIVERY", "", "Pay on Delivery", true),
                new PaymentSettings("MOMO_CODE", "", "Mobile Money Code", true),
                new PaymentSettings("MTN_NUMBER", "", "MTN Mobile Money", true),
                new PaymentSettings("TIGO_NUMBER", "", "Tigo Cash", true),
                new PaymentSettings("AIRTEL_NUMBER", "", "Airtel Money", true)
            );

            for (PaymentSettings setting : defaultPaymentSettings) {
                paymentSettingsRepository.findByPaymentMethod(setting.getPaymentMethod())
                    .orElseGet(() -> {
                        logger.info("Creating default payment setting: {}", setting.getPaymentMethod());
                        return paymentSettingsRepository.save(setting);
                    });
            }
            logger.info("Payment settings initialization completed");
        } catch (Exception e) {
            logger.error("Error initializing payment settings. The table may not exist yet. " +
                    "Hibernate will create it automatically, or you can run the migration SQL manually.", e);
        }
    }
}
