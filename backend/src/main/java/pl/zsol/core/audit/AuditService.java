package pl.zsol.core.audit;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.zsol.core.api.AuditApi;
import pl.zsol.shared.web.CorrelationIdFilter;

@Service
class AuditService implements AuditApi {

    private final AuditEventRepository events;
    private final Clock clock;

    AuditService(AuditEventRepository events, Clock clock) {
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Level level, UUID accountId, String component, String kind, UUID objectId, String description) {
        String correlation = CorrelationIdFilter.current();
        UUID correlationId = correlation == null ? null : UUID.fromString(correlation);
        String process = accountId == null ? "SYSTEM" : null;
        Instant occurredAt = clock.instant().truncatedTo(ChronoUnit.MICROS);
        events.save(new CoreAuditEventEntity(accountId, process, occurredAt, kind, level.name(), objectId,
                component, correlationId, description));
    }
}
