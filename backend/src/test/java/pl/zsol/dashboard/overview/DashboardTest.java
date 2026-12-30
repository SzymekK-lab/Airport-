package pl.zsol.dashboard.overview;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import pl.zsol.core.api.Role;
import pl.zsol.flights.api.FlightStats;
import pl.zsol.flights.api.FlightStatus;
import pl.zsol.flights.api.FlightView;
import pl.zsol.flights.api.FlightsApi;
import pl.zsol.support.IntegrationTest;

/** WBS 1.2.2.1. Zegar stoi na 00:30 czasu polskiego, gdy w UTC jest jeszcze poprzedni dzień. */
class DashboardTest extends IntegrationTest {

    private static final Instant NOW = Instant.parse("2027-01-14T23:30:00Z");
    private static final Instant TOMORROW = Instant.parse("2027-01-15T23:00:00Z");

    @MockitoBean
    FlightsApi flights;
    @MockitoBean
    Clock clock;

    @BeforeEach
    void stopClock() {
        when(clock.instant()).thenReturn(NOW);
    }

    @Test
    void delayedFlightsMatchFlightsModuleForSamePeriod() throws Exception {
        when(flights.stats(Instant.parse("2027-01-14T23:00:00Z"), TOMORROW)).thenReturn(new FlightStats(9, 2, 1));
        when(flights.stats(Instant.parse("2027-01-08T23:00:00Z"), TOMORROW)).thenReturn(new FlightStats(60, 7, 3));
        when(flights.stats(Instant.parse("2026-12-16T23:00:00Z"), TOMORROW)).thenReturn(new FlightStats(250, 31, 8));

        dashboard(Role.DIRECTOR, "TODAY").andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("2027-01-15"))
                .andExpect(jsonPath("$.to").value("2027-01-15"))
                .andExpect(jsonPath("$.flights.flights").value(9))
                .andExpect(jsonPath("$.flights.delayed").value(2))
                .andExpect(jsonPath("$.flights.cancelled").value(1));
        dashboard(Role.DIRECTOR, "LAST_7_DAYS").andExpect(jsonPath("$.flights.delayed").value(7));
        dashboard(Role.ADMINISTRATION, "LAST_30_DAYS").andExpect(jsonPath("$.flights.delayed").value(31));
    }

    @Test
    void failingModuleDoesNotHideOthers() throws Exception {
        when(flights.stats(any(), any())).thenThrow(new IllegalStateException("awaria M1"));
        when(flights.flightsBetween(any(), any())).thenThrow(new IllegalStateException("awaria M1"));

        dashboard(Role.DIRECTOR, "TODAY").andExpect(status().isOk())
                .andExpect(jsonPath("$.flights").isEmpty())
                .andExpect(jsonPath("$.upcomingFlights").isEmpty())
                .andExpect(jsonPath("$.reservations.reservations").isNumber())
                .andExpect(jsonPath("$.checkIns.checkIns").isNumber())
                .andExpect(jsonPath("$.baggage.baggage").isNumber())
                .andExpect(jsonPath("$.staff.activeEmployees").isNumber())
                .andExpect(jsonPath("$.security.incidents").isNumber());
    }

    @Test
    void upcomingFlightsAreSortedAndSkipArrivalsAndCancelled() throws Exception {
        when(flights.flightsBetween(any(), any())).thenReturn(List.of(
                flight("ZS3", NOW.plusSeconds(7200), FlightStatus.DELAYED),
                flight("ZS1", NOW.minusSeconds(3600), FlightStatus.DEPARTED),
                flight("ZS4", NOW.plusSeconds(1800), FlightStatus.CANCELLED),
                flight("ZS2", NOW.plusSeconds(3600), FlightStatus.SCHEDULED)));

        dashboard(Role.DIRECTOR, "TODAY")
                .andExpect(jsonPath("$.upcomingFlights.length()").value(2))
                .andExpect(jsonPath("$.upcomingFlights[0].number").value("ZS2"))
                .andExpect(jsonPath("$.upcomingFlights[1].number").value("ZS3"));
    }

    @Test
    void otherRolesAndUnknownPeriodAreRejected() throws Exception {
        dashboard(Role.PASSENGER, "TODAY").andExpect(status().isForbidden());
        dashboard(Role.TECHNICIAN, "TODAY").andExpect(status().isForbidden());
        dashboard(Role.DIRECTOR, "ROK").andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/dashboard")).andExpect(status().isUnauthorized());
    }

    private ResultActions dashboard(Role role, String period) throws Exception {
        return mvc.perform(get("/api/v1/dashboard").param("period", period).with(as(role)));
    }

    private static FlightView flight(String number, Instant departure, FlightStatus status) {
        return new FlightView(UUID.randomUUID(), number, "ZSOL Air", null, 0, UUID.randomUUID(), "KRK",
                UUID.randomUUID(), "WAW", departure, departure.plusSeconds(7200), status);
    }
}
