package pl.zsol.dashboard.report;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.dashboard.DateRange;
import pl.zsol.shared.error.BusinessRuleException;
import pl.zsol.shared.error.ForbiddenException;
import pl.zsol.shared.error.NotFoundException;
import pl.zsol.shared.web.PageResponse;

/** Uprawnienia, okres i historia raportów. Każdy widzi tylko własne raporty. */
@Service
class ReportService {

    static final int MAX_DAYS = 92;
    private static final int MAX_PAGE_SIZE = 100;

    private final ReportRepository reports;
    private final AuditApi audit;
    private final Clock clock;

    ReportService(ReportRepository reports, AuditApi audit, Clock clock) {
        this.reports = reports;
        this.audit = audit;
        this.clock = clock;
    }

    List<ReportTypeResponse> types(CurrentUser user) {
        return allowedTypes(user).stream().map(ReportTypeResponse::of).toList();
    }

    /** Sprawdza prośbę, zanim moduły zostaną zapytane o dane, i zwraca okres raportu. */
    DateRange validate(CreateReportRequest request, CurrentUser user) {
        if (!request.type().allowedFor(user)) {
            throw new ForbiddenException("Twoja rola nie obejmuje tego raportu.");
        }
        if (request.flightStatus() != null && !request.type().flightStatusFilter()) {
            throw new BusinessRuleException("Status lotu można wybrać tylko w raporcie lotów.");
        }
        if (!request.type().periodic()) {
            LocalDate today = LocalDate.ofInstant(clock.instant(), DateRange.ZONE);
            return new DateRange(today, today);
        }
        if (request.from() == null || request.to() == null) {
            throw new BusinessRuleException("Podaj początek i koniec okresu.");
        }
        if (request.to().isBefore(request.from())) {
            throw new BusinessRuleException("Koniec okresu nie może być przed początkiem.");
        }
        if (ChronoUnit.DAYS.between(request.from(), request.to()) >= MAX_DAYS) {
            throw new BusinessRuleException("Okres może mieć najwyżej " + MAX_DAYS + " dni.");
        }
        return new DateRange(request.from(), request.to());
    }

    @Transactional
    public ReportResponse save(CreateReportRequest request, DateRange range, ReportContent content,
            CurrentUser author) {
        // Baza przechowuje mikrosekundy, więc odpowiedź ma ten sam czas co późniejszy odczyt
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
        var report = reports.save(new ReportEntity(author.accountId(), request.type(), range,
                new ReportFilters(request.flightStatus()), content, now));
        audit.log(AuditApi.Level.INFO, author.accountId(), "dashboard", "REPORT_GENERATED", report.getId(),
                "Utworzono raport: " + request.type().title());
        return ReportResponse.of(report);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportSummary> history(CurrentUser user, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE));
        return PageResponse.of(reports.findByAuthorIdAndTypeInOrderByCreatedAtDescIdAsc(user.accountId(),
                allowedTypes(user), pageable), ReportSummary::of);
    }

    @Transactional(readOnly = true)
    public ReportResponse get(UUID id, CurrentUser user) {
        return find(id, user);
    }

    @Transactional
    public ReportResponse export(UUID id, ReportFormat format, CurrentUser user) {
        var report = find(id, user);
        audit.log(AuditApi.Level.INFO, user.accountId(), "dashboard", "REPORT_EXPORTED", id,
                "Pobrano raport w formacie " + format);
        return report;
    }

    /** Cudzy raport wygląda jak nieistniejący. Po utracie roli własne raporty też przestają być dostępne. */
    private ReportResponse find(UUID id, CurrentUser user) {
        return reports.findByIdAndAuthorId(id, user.accountId())
                .filter(r -> r.getType().allowedFor(user))
                .map(ReportResponse::of)
                .orElseThrow(() -> new NotFoundException("Nie znaleziono raportu."));
    }

    private static List<ReportType> allowedTypes(CurrentUser user) {
        return Stream.of(ReportType.values()).filter(t -> t.allowedFor(user)).toList();
    }
}
