package pl.zsol.dashboard.report;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Pozycja historii, bez treści raportu. */
record ReportSummary(UUID id, String title, boolean periodic, LocalDate from, LocalDate to, Instant createdAt,
        int rowCount) {

    static ReportSummary of(ReportEntity r) {
        return new ReportSummary(r.getId(), r.getType().title(), r.getType().periodic(), r.getDateFrom(),
                r.getDateTo(), r.getCreatedAt(), r.getContent().rows().size());
    }
}
