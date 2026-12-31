package pl.zsol.core.audit;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "core", name = "audit_event")
class CoreAuditEventEntity {

    @Id
    private UUID id;
    private UUID accountId;
    private String process;
    private Instant occurredAt;
    private String kind;
    private String level;
    private UUID objectId;
    private String component;
    private UUID correlationId;
    private String description;

    protected CoreAuditEventEntity() {
    }

    CoreAuditEventEntity(UUID accountId, String process, Instant occurredAt, String kind, String level,
            UUID objectId, String component, UUID correlationId, String description) {
        this.id = UUID.randomUUID();
        this.accountId = accountId;
        this.process = process;
        this.occurredAt = occurredAt;
        this.kind = kind;
        this.level = level;
        this.objectId = objectId;
        this.component = component;
        this.correlationId = correlationId;
        this.description = description;
    }

    UUID getId() {
        return id;
    }

    UUID getAccountId() {
        return accountId;
    }

    Instant getOccurredAt() {
        return occurredAt;
    }

    String getKind() {
        return kind;
    }

    String getLevel() {
        return level;
    }

    UUID getObjectId() {
        return objectId;
    }

    String getComponent() {
        return component;
    }

    UUID getCorrelationId() {
        return correlationId;
    }

    String getDescription() {
        return description;
    }
}
