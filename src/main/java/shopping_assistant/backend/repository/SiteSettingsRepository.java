package shopping_assistant.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_assistant.backend.model.SiteSettings;

import java.util.List;
import java.util.Optional;

public interface SiteSettingsRepository extends JpaRepository<SiteSettings, Long> {
    Optional<SiteSettings> findBySettingKey(String settingKey);
    List<SiteSettings> findByIsActiveTrue();
    boolean existsBySettingKey(String settingKey);
}
