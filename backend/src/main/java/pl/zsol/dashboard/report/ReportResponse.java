package pl.zsol.dashboard.report;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import pl.zsol.flights.api.FlightStatus;

/** @param fileName nazwa pobieranego pliku bez rozszerzenia */
record ReportResponse(UUID id, ReportType type, String title, boolean periodic, LocalDate from, LocalDate to,
        FlightStatus flightStatus, Instant createdAt, String fileName, ReportContent content) {

    static ReportResponse of(ReportEntity r) {
        String period = r.getDateFrom().equals(r.getDateTo()) ? r.getDateFrom().toString()
                : r.getDateFrom() + "_" + r.getDateTo();
        return new ReportResponse(r.getId(), r.getType(), r.getType().title(), r.getType().periodic(),
                r.getDateFrom(), r.getDateTo(), r.getFilters().flightStatus(), r.getCreatedAt(),
                "raport-" + r.getType().slug() + "-" + period, r.getContent());
    }

    /** Okres do nagłówka pliku. */
    String periodText() {
        return periodic ? ReportGenerator.DATE.format(from) + " – " + ReportGenerator.DATE.format(to)
                : "stan na " + ReportGenerator.DATE_TIME.format(createdAt);
    }
}
