package pl.zsol.dashboard.overview;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import pl.zsol.dashboard.DateRange;
import pl.zsol.dashboard.ModuleStats;
import pl.zsol.flights.api.FlightStatus;
import pl.zsol.flights.api.FlightView;
import pl.zsol.flights.api.FlightsApi;

@Service
class DashboardService {

    private static final int UPCOMING_DAYS = 7;
    private static final int UPCOMING_LIMIT = 3;

    private final ModuleStats stats;
    private final FlightsApi flights;
    private final Clock clock;

    DashboardService(ModuleStats stats, FlightsApi flights, Clock clock) {
        this.stats = stats;
        this.flights = flights;
        this.clock = clock;
    }

    DashboardResponse overview(DashboardPeriod period) {
        Instant now = clock.instant();
        LocalDate today = LocalDate.ofInstant(now, DateRange.ZONE);
        DateRange range = period.endingOn(today);
        var s = stats.collect(range);
        return new DashboardResponse(period, range.from(), range.to(), now, s.flights(), s.reservations(),
                s.checkIns(), s.baggage(), s.staff(), s.security(),
                ModuleStats.orNull("flights", () -> upcoming(now, today)));
    }

    /** flightsBetween zwraca też loty, które w tym czasie tylko lądują, dlatego sprawdzamy sam odlot. */
    private List<UpcomingFlight> upcoming(Instant now, LocalDate today) {
        Instant end = new DateRange(today, today.plusDays(UPCOMING_DAYS)).end();
        return flights.flightsBetween(now, end).stream()
                .filter(f -> !f.departureAt().isBefore(now) && f.departureAt().isBefore(end))
                .filter(f -> f.status() != FlightStatus.CANCELLED)
                .sorted(Comparator.comparing(FlightView::departureAt))
                .limit(UPCOMING_LIMIT)
                .map(UpcomingFlight::of)
                .toList();
    }
}
