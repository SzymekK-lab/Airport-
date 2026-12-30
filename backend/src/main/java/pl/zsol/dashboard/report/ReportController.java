package pl.zsol.dashboard.report;

import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.shared.web.PageResponse;

/** Rola otwiera adres, a ReportType rozstrzyga, które rodzaje raportów są dla niej dostępne. */
@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMINISTRATION', 'TECHNICIAN', 'SECURITY_OFFICER')")
class ReportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final ReportService reports;
    private final ReportGenerator generator;

    ReportController(ReportService reports, ReportGenerator generator) {
        this.reports = reports;
        this.generator = generator;
    }

    @GetMapping("/types")
    List<ReportTypeResponse> types(@AuthenticationPrincipal CurrentUser user) {
        return reports.types(user);
    }

    /** Dane zbieramy przed transakcją zapisu, bo błąd innego modułu mógłby ją unieważnić. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ReportResponse create(@Valid @RequestBody CreateReportRequest request,
            @AuthenticationPrincipal CurrentUser user) {
        var range = reports.validate(request, user);
        var content = generator.generate(request.type(), range, request.flightStatus());
        return reports.save(request, range, content, user);
    }

    @GetMapping
    PageResponse<ReportSummary> history(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, @AuthenticationPrincipal CurrentUser user) {
        return reports.history(user, page, size);
    }

    @GetMapping("/{id}")
    ReportResponse get(@PathVariable UUID id, @AuthenticationPrincipal CurrentUser user) {
        return reports.get(id, user);
    }

    @GetMapping("/{id}/csv")
    ResponseEntity<byte[]> csv(@PathVariable UUID id, @AuthenticationPrincipal CurrentUser user) {
        var report = reports.export(id, ReportFormat.CSV, user);
        return file(CsvWriter.write(report), CSV, report.fileName() + ".csv");
    }

    @GetMapping("/{id}/pdf")
    ResponseEntity<byte[]> pdf(@PathVariable UUID id, @AuthenticationPrincipal CurrentUser user) {
        var report = reports.export(id, ReportFormat.PDF, user);
        return file(PdfWriter.write(report), MediaType.APPLICATION_PDF, report.fileName() + ".pdf");
    }

    private static ResponseEntity<byte[]> file(byte[] body, MediaType type, String name) {
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(name).build().toString())
                .body(body);
    }
}
