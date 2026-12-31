package pl.zsol.core.audit;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zsol.shared.error.BusinessRuleException;
import pl.zsol.shared.error.NotFoundException;
import pl.zsol.shared.web.PageResponse;

@Service
class AuditEventQueryService {

    private static final int MAX_PAGE_SIZE = 100;

    private final AuditEventRepository events;

    AuditEventQueryService(AuditEventRepository events) {
        this.events = events;
    }

    @Transactional(readOnly = true)
    PageResponse<AuditEventResponse> search(Instant from, Instant to, String kind, UUID accountId,
            int page, int size) {
        if (from != null && to != null && !from.isBefore(to)) {
            throw new BusinessRuleException("Koniec okresu musi być późniejszy niż początek.");
        }
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("occurredAt"), Sort.Order.asc("id")));
        return PageResponse.of(events.findAll(filters(from, to, kind, accountId), pageable),
                AuditEventResponse::of);
    }

    @Transactional(readOnly = true)
    AuditEventResponse get(UUID id) {
        return events.findById(id).map(AuditEventResponse::of)
                .orElseThrow(() -> new NotFoundException("Nie znaleziono wpisu dziennika."));
    }

    private static Specification<CoreAuditEventEntity> filters(Instant from, Instant to, String kind,
            UUID accountId) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();
            if (from != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("occurredAt"), from));
            }
            if (to != null) {
                predicates.add(builder.lessThan(root.get("occurredAt"), to));
            }
            if (kind != null && !kind.isBlank()) {
                predicates.add(builder.equal(root.get("kind"), kind));
            }
            if (accountId != null) {
                predicates.add(builder.equal(root.get("accountId"), accountId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
