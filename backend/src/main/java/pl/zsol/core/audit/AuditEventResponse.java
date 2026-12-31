package pl.zsol.core.audit;

import java.time.Instant;
import java.util.UUID;

record AuditEventResponse(UUID id, UUID accountId, String component, String kind, String level,
        Instant occurredAt, UUID objectId, UUID correlationId, String description) {

    static AuditEventResponse of(CoreAuditEventEntity event) {
        return new AuditEventResponse(event.getId(), event.getAccountId(), event.getComponent(), event.getKind(),
                event.getLevel(), event.getOccurredAt(), event.getObjectId(), event.getCorrelationId(),
                event.getDescription());
    }
}
