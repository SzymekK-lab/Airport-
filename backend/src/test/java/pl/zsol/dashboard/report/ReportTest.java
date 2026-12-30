package pl.zsol.dashboard.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.Role;
import pl.zsol.flights.api.FlightStatus;
import pl.zsol.flights.api.FlightView;
import pl.zsol.flights.api.FlightsApi;
import pl.zsol.reservations.api.ReservationStats;
import pl.zsol.reservations.api.ReservationsApi;
import pl.zsol.shared.demo.DemoIds;
import pl.zsol.support.IntegrationTest;

/** WF-038 i WBS 1.2.2.2. */
class ReportTest extends IntegrationTest {

    private static final Instant FROM = Instant.parse("2027-01-09T23:00:00Z");
    private static final Instant TO = Instant.parse("2027-01-12T23:00:00Z");

    @MockitoBean
    FlightsApi flights;
    @MockitoBean
    ReservationsApi reservations;
    @MockitoBean
    AuditApi audit;
    @Autowired
    EntityManager entityManager;

    @Test
    void filesHaveSameRowsAndPeriodAsScreen() throws Exception {
        when(flights.flightsBetween(FROM, TO)).thenReturn(List.of(
                flight("ZS2", "2027-01-11T10:00:00Z", FlightStatus.DELAYED),
                flight("ZS1", "2027-01-10T10:00:00Z", FlightStatus.DELAYED),
                flight("ZS3", "2027-01-11T12:00:00Z", FlightStatus.SCHEDULED)));

        String id = idOf(create(Role.ADMINISTRATION, """
                {"type": "FLIGHTS", "from": "2027-01-10", "to": "2027-01-12", "flightStatus": "DELAYED"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content.rows.length()").value(2))
                .andExpect(jsonPath("$.content.rows[0][0]").value("ZS1"))
                .andExpect(jsonPath("$.content.rows[0][3]").value("10.01.2027 11:00")));

        // Dane w module zmieniły się po utworzeniu raportu, a plik nadal odpowiada ekranowi
        when(flights.flightsBetween(any(), any())).thenReturn(List.of());
        entityManager.flush();
        entityManager.clear();

        String csv = new String(download(id, "csv", Role.ADMINISTRATION), StandardCharsets.UTF_8);
        assertThat(csv).startsWith("\uFEFFRaport;Loty\r\n")
                .contains("Okres;10.01.2027 – 12.01.2027\r\n", "Status lotu;Opóźniony\r\n", "Liczba pozycji;2\r\n",
                        "ZS1;Żółte Linie;KRK – WAW;10.01.2027 11:00;", "\r\nZS2;")
                .doesNotContain("ZS3");

        String pdf = pdfText(download(id, "pdf", Role.ADMINISTRATION));
        assertThat(pdf).contains("Okres: 10.01.2027 – 12.01.2027", "Status lotu: Opóźniony", "Liczba pozycji: 2",
                "ZS1 Żółte Linie", "ZS2").doesNotContain("ZS3");
        verify(audit).log(eq(AuditApi.Level.INFO), eq(DemoIds.ACCOUNT_ADMINISTRATION), eq("dashboard"),
                eq("REPORT_GENERATED"), eq(UUID.fromString(id)), any());
    }

    @Test
    void reservationsAreSummedDayByDay() throws Exception {
        when(reservations.stats(any(), any())).thenReturn(new ReservationStats(0, 0, BigDecimal.ZERO));
        when(reservations.stats(FROM, Instant.parse("2027-01-10T23:00:00Z")))
                .thenReturn(new ReservationStats(2, 3, new BigDecimal("400.50")));
        when(reservations.stats(Instant.parse("2027-01-11T23:00:00Z"), TO))
                .thenReturn(new ReservationStats(1, 1, new BigDecimal("1200")));

        create(Role.DIRECTOR, """
                {"type": "RESERVATIONS", "from": "2027-01-10", "to": "2027-01-12"}""")
                .andExpect(jsonPath("$.content.rows.length()").value(3))
                .andExpect(jsonPath("$.content.rows[0][3]").value("400,50"))
                .andExpect(jsonPath("$.content.summary[0].value").value("3"))
                .andExpect(jsonPath("$.content.summary[1].value").value("4"))
                .andExpect(jsonPath("$.content.summary[2].value").value("1600,50"));
    }

    @Test
    void operationsReportSurvivesModuleFailure() throws Exception {
        when(reservations.stats(any(), any())).thenThrow(new IllegalStateException("awaria M2"));

        create(Role.DIRECTOR, """
                {"type": "OPERATIONS", "from": "2027-01-10", "to": "2027-01-12"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content.rows[3][2]").value("brak danych"))
                .andExpect(jsonPath("$.content.rows[11][2]").value("6"));
    }

    @Test
    void roleDecidesWhichReportsAreAvailable() throws Exception {
        String period = ", \"from\": \"2027-01-10\", \"to\": \"2027-01-12\"}";
        create(Role.TECHNICIAN, "{\"type\": \"FAULTS\"}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.periodic").value(false));
        create(Role.SECURITY_OFFICER, "{\"type\": \"INCIDENTS\"" + period).andExpect(status().isCreated());
        create(Role.TECHNICIAN, "{\"type\": \"INCIDENTS\"" + period).andExpect(status().isForbidden());
        create(Role.SECURITY_OFFICER, "{\"type\": \"FLIGHTS\"" + period).andExpect(status().isForbidden());
        create(Role.DIRECTOR, "{\"type\": \"FAULTS\"}").andExpect(status().isForbidden());
        create(Role.PASSENGER, "{\"type\": \"FLIGHTS\"" + period).andExpect(status().isForbidden());

        mvc.perform(get("/api/v1/reports/types").with(as(Role.TECHNICIAN)))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].type").value("FAULTS"));
    }

    @Test
    void historyShowsOnlyOwnReports() throws Exception {
        String id = idOf(create(Role.DIRECTOR, """
                {"type": "FLIGHTS", "from": "2027-01-10", "to": "2027-01-12"}"""));

        mvc.perform(get("/api/v1/reports").with(as(Role.DIRECTOR)))
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.items[0].id").value(id));
        mvc.perform(get("/api/v1/reports").with(as(Role.ADMINISTRATION))).andExpect(jsonPath("$.total").value(0));
        for (String path : List.of("", "/csv", "/pdf")) {
            mvc.perform(get("/api/v1/reports/" + id + path).with(as(Role.ADMINISTRATION)))
                    .andExpect(status().isNotFound());
        }
        // To samo konto po odebraniu roli dyrektora
        mvc.perform(get("/api/v1/reports/" + id).with(as(Role.TECHNICIAN, DemoIds.ACCOUNT_DIRECTOR)))
                .andExpect(status().isNotFound());
    }

    @Test
    void wrongPeriodIsRejected() throws Exception {
        create(Role.DIRECTOR, "{\"type\": \"FLIGHTS\"}").andExpect(status().isUnprocessableContent());
        create(Role.DIRECTOR, """
                {"type": "FLIGHTS", "from": "2027-01-12", "to": "2027-01-10"}""")
                .andExpect(status().isUnprocessableContent());
        create(Role.DIRECTOR, """
                {"type": "FLIGHTS", "from": "2027-01-01", "to": "2027-04-02"}""").andExpect(status().isCreated());
        create(Role.DIRECTOR, """
                {"type": "FLIGHTS", "from": "2027-01-01", "to": "2027-04-03"}""")
                .andExpect(status().isUnprocessableContent());
        create(Role.DIRECTOR, "{}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.type").exists());
    }

    private ResultActions create(Role role, String body) throws Exception {
        return mvc.perform(post("/api/v1/reports").with(as(role)).contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private byte[] download(String id, String format, Role role) throws Exception {
        return mvc.perform(get("/api/v1/reports/" + id + "/" + format).with(as(role))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
    }

    private static String idOf(ResultActions created) throws Exception {
        return JsonPath.read(created.andReturn().getResponse().getContentAsString(), "$.id");
    }

    static String pdfText(byte[] pdf) throws Exception {
        try (var document = Loader.loadPDF(pdf)) {
            return new PDFTextStripper().getText(document);
        }
    }

    private static FlightView flight(String number, String departure, FlightStatus status) {
        Instant at = Instant.parse(departure);
        return new FlightView(UUID.randomUUID(), number, "Żółte Linie", null, 0, UUID.randomUUID(), "KRK",
                UUID.randomUUID(), "WAW", at, at.plusSeconds(3600), status);
    }
}
