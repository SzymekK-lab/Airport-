package pl.zsol.core.audit;

import java.time.Instant;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.zsol.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/audit-events")
@PreAuthorize("hasRole('SYSTEM_ADMIN')")
class AuditEventController {

    private final AuditEventQueryService audit;

    AuditEventController(AuditEventQueryService audit) {
        this.audit = audit;
    }

    @GetMapping
    PageResponse<AuditEventResponse> search(@RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to, @RequestParam(required = false) String kind,
            @RequestParam(required = false) UUID accountId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return audit.search(from, to, kind, accountId, page, size);
    }

    @GetMapping("/{id}")
    AuditEventResponse get(@PathVariable UUID id) {
        return audit.get(id);
    }
}
