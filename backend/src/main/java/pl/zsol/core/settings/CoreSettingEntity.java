package pl.zsol.core.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "core", name = "setting")
class CoreSettingEntity {

    @Id
    private UUID id;
    @Column(name = "key")
    private String key;
    private String value;
    private UUID authorId;
    private Instant changedAt;

    protected CoreSettingEntity() {
    }

    CoreSettingEntity(String key, String value, UUID authorId, Instant changedAt) {
        this.id = UUID.randomUUID();
        this.key = key;
        this.value = value;
        this.authorId = authorId;
        this.changedAt = changedAt;
    }

    void update(String value, UUID authorId, Instant changedAt) {
        this.value = value;
        this.authorId = authorId;
        this.changedAt = changedAt;
    }

    UUID getId() {
        return id;
    }

    String getKey() {
        return key;
    }

    String getValue() {
        return value;
    }

    UUID getAuthorId() {
        return authorId;
    }

    Instant getChangedAt() {
        return changedAt;
    }
}
