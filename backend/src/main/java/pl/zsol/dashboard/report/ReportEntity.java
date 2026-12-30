package pl.zsol.dashboard.report;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pl.zsol.dashboard.DateRange;

/** Wpis w historii raportów. Po utworzeniu się nie zmienia. */
@Entity
@Table(schema = "core", name = "report")
class ReportEntity {

    @Id
    private UUID id;
    private UUID authorId;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private ReportType type;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Instant createdAt;
    @JdbcTypeCode(SqlTypes.JSON)
    private ReportFilters filters;
    @Column(name = "content")
    @JdbcTypeCode(SqlTypes.JSON)
    private ReportContent content;

    protected ReportEntity() {
    }

    ReportEntity(UUID authorId, ReportType type, DateRange range, ReportFilters filters, ReportContent content,
            Instant createdAt) {
        this.id = UUID.randomUUID();
        this.authorId = authorId;
        this.type = type;
        this.dateFrom = range.from();
        this.dateTo = range.to();
        this.filters = filters;
        this.content = content;
        this.createdAt = createdAt;
    }

    UUID getId() {
        return id;
    }

    ReportType getType() {
        return type;
    }

    LocalDate getDateFrom() {
        return dateFrom;
    }

    LocalDate getDateTo() {
        return dateTo;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    ReportFilters getFilters() {
        return filters;
    }

    ReportContent getContent() {
        return content;
    }
}
