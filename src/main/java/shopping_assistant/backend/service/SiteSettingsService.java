package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.SiteSettings;
import shopping_assistant.backend.repository.SiteSettingsRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SiteSettingsService {

    private final SiteSettingsRepository siteSettingsRepository;

    public SiteSettingsService(SiteSettingsRepository siteSettingsRepository) {
        this.siteSettingsRepository = siteSettingsRepository;
    }

    // Get all active settings as a map
    public Map<String, String> getActiveSettings() {
        List<SiteSettings> activeSettings = siteSettingsRepository.findByIsActiveTrue();
        Map<String, String> settingsMap = new HashMap<>();
        for (SiteSettings setting : activeSettings) {
            settingsMap.put(setting.getSettingKey(), setting.getSettingValue());
        }
        return settingsMap;
    }

    // Get a specific setting by key
    public Optional<String> getSettingValue(String key) {
        Optional<SiteSettings> setting = siteSettingsRepository.findBySettingKey(key);
        return setting.map(SiteSettings::getSettingValue);
    }

    // Get all settings (for admin)
    public List<SiteSettings> getAllSettings() {
        return siteSettingsRepository.findAll();
    }

    // Create or update a setting
    public SiteSettings saveSetting(String key, String value, Boolean isActive) {
        Optional<SiteSettings> existingSetting = siteSettingsRepository.findBySettingKey(key);
        
        if (existingSetting.isPresent()) {
            SiteSettings setting = existingSetting.get();
            setting.setSettingValue(value);
            if (isActive != null) {
                setting.setIsActive(isActive);
            }
            return siteSettingsRepository.save(setting);
        } else {
            SiteSettings newSetting = new SiteSettings(key, value, isActive);
            return siteSettingsRepository.save(newSetting);
        }
    }

    // Delete a setting
    public void deleteSetting(String key) {
        Optional<SiteSettings> setting = siteSettingsRepository.findBySettingKey(key);
        if (setting.isPresent()) {
            siteSettingsRepository.delete(setting.get());
        }
    }

    // Get setting by ID
    public Optional<SiteSettings> getSettingById(Long id) {
        return siteSettingsRepository.findById(id);
    }
}
