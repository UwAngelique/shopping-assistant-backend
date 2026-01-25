package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.SiteSettings;
import shopping_assistant.backend.service.SiteSettingsService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/site-settings")
@CrossOrigin(origins = "*")
public class SiteSettingsController {

    private final SiteSettingsService siteSettingsService;

    public SiteSettingsController(SiteSettingsService siteSettingsService) {
        this.siteSettingsService = siteSettingsService;
    }

    // GET - Get all active settings (for public)
    @GetMapping("/active")
    public ResponseEntity<Map<String, String>> getActiveSettings() {
        Map<String, String> settings = siteSettingsService.getActiveSettings();
        return ResponseEntity.ok(settings);
    }

    // GET - Get all settings (for admin)
    @GetMapping
    public ResponseEntity<List<SiteSettings>> getAllSettings() {
        List<SiteSettings> settings = siteSettingsService.getAllSettings();
        return ResponseEntity.ok(settings);
    }

    // GET - Get a specific setting by key
    @GetMapping("/{key}")
    public ResponseEntity<?> getSettingByKey(@PathVariable String key) {
        return siteSettingsService.getSettingValue(key)
                .<ResponseEntity<?>>map(value -> ResponseEntity.ok(Map.of("key", key, "value", value)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Setting not found")));
    }

    // POST - Create or update a setting
    @PostMapping
    public ResponseEntity<?> saveSetting(@RequestBody SettingRequest request) {
        if (request.getKey() == null || request.getKey().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Setting key is required"));
        }

        try {
            SiteSettings setting = siteSettingsService.saveSetting(
                    request.getKey().trim(),
                    request.getValue(),
                    request.getIsActive()
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Setting saved successfully",
                    "setting", setting
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to save setting: " + e.getMessage()));
        }
    }

    // PUT - Update a setting
    @PutMapping("/{key}")
    public ResponseEntity<?> updateSetting(@PathVariable String key, @RequestBody SettingRequest request) {
        try {
            SiteSettings setting = siteSettingsService.saveSetting(
                    key,
                    request.getValue(),
                    request.getIsActive()
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Setting updated successfully",
                    "setting", setting
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update setting: " + e.getMessage()));
        }
    }

    // DELETE - Delete a setting
    @DeleteMapping("/{key}")
    public ResponseEntity<?> deleteSetting(@PathVariable String key) {
        try {
            siteSettingsService.deleteSetting(key);
            return ResponseEntity.ok(Map.of("message", "Setting deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete setting: " + e.getMessage()));
        }
    }

    // Inner class for request body
    public static class SettingRequest {
        private String key;
        private String value;
        private Boolean isActive;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public Boolean getIsActive() {
            return isActive;
        }

        public void setIsActive(Boolean isActive) {
            this.isActive = isActive;
        }
    }
}
