package shopping_assistant.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "site_settings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SiteSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "setting_key", nullable = false, unique = true, length = 100)
    private String settingKey;

    @Column(name = "setting_value", length = 5000)
    private String settingValue;

    @Column(name = "is_active")
    private Boolean isActive;

    // Constructors
    public SiteSettings() {}

    public SiteSettings(String settingKey, String settingValue, Boolean isActive) {
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.isActive = isActive != null ? isActive : true;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive != null ? isActive : true;
    }
}
