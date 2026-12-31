package pl.zsol.core.settings;

import java.time.Instant;
import java.util.UUID;

record SettingResponse(UUID id, String key, String value, UUID authorId, Instant changedAt) {

    static SettingResponse of(CoreSettingEntity setting) {
        return new SettingResponse(setting.getId(), setting.getKey(), setting.getValue(), setting.getAuthorId(),
                setting.getChangedAt());
    }
}
