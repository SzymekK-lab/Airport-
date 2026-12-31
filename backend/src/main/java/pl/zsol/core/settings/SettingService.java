package pl.zsol.core.settings;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.core.api.SettingsApi;

@Service
class SettingService implements SettingsApi {

    private final CoreSettingRepository settings;
    private final AuditApi audit;
    private final Clock clock;

    SettingService(CoreSettingRepository settings, AuditApi audit, Clock clock) {
        this.settings = settings;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public String get(String key, String defaultValue) {
        return settings.findByKey(key).map(CoreSettingEntity::getValue).orElse(defaultValue);
    }

    @Transactional(readOnly = true)
    public List<SettingResponse> list() {
        return settings.findAllByOrderByKey().stream().map(SettingResponse::of).toList();
    }

    @Transactional
    public SettingResponse update(String key, String value, CurrentUser author) {
        Instant changedAt = clock.instant().truncatedTo(ChronoUnit.MICROS);
        var setting = settings.findByKey(key).orElse(null);
        if (setting == null) {
            setting = new CoreSettingEntity(key, value, author.accountId(), changedAt);
        } else {
            setting.update(value, author.accountId(), changedAt);
        }
        var saved = settings.saveAndFlush(setting);
        audit.log(AuditApi.Level.INFO, author.accountId(), "core", "SETTING_CHANGED", saved.getId(),
                "Zmieniono parametr " + key + ".");
        return SettingResponse.of(saved);
    }
}
