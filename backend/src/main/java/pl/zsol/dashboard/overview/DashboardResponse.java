package pl.zsol.dashboard.overview;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import pl.zsol.baggage.api.BaggageStats;
import pl.zsol.checkin.api.CheckInStats;
import pl.zsol.flights.api.FlightStats;
import pl.zsol.reservations.api.ReservationStats;
import pl.zsol.security.api.SecurityStats;
import pl.zsol.staff.api.StaffStats;

/**
 * Wskaźniki modułu, który nie odpowiedział, mają wartość null.
 *
 * @param upcomingFlights najbliższe loty, niezależnie od wybranego okresu
 */
record DashboardResponse(
        DashboardPeriod period,
        LocalDate from,
        LocalDate to,
        Instant generatedAt,
        FlightStats flights,
        ReservationStats reservations,
        CheckInStats checkIns,
        BaggageStats baggage,
        StaffStats staff,
        SecurityStats security,
        List<UpcomingFlight> upcomingFlights) {
}
