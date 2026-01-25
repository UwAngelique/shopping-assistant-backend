package shopping_assistant.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "payment_settings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PaymentSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_method", nullable = false, unique = true, length = 50)
    private String paymentMethod; // MOMO_CODE, MTN_NUMBER, TIGO_NUMBER, AIRTEL_NUMBER, ON_DELIVERY

    @Column(name = "payment_value", length = 100)
    private String paymentValue; // The code or number

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "display_name", length = 100)
    private String displayName; // User-friendly name

    // Constructors
    public PaymentSettings() {
        this.isActive = true;
    }

    public PaymentSettings(String paymentMethod, String paymentValue, String displayName, Boolean isActive) {
        this.paymentMethod = paymentMethod;
        this.paymentValue = paymentValue;
        this.displayName = displayName;
        this.isActive = isActive != null ? isActive : true;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive != null ? isActive : true;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
