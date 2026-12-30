package pl.zsol.dashboard;

import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.zsol.baggage.api.BaggageApi;
import pl.zsol.baggage.api.BaggageStats;
import pl.zsol.checkin.api.CheckInApi;
import pl.zsol.checkin.api.CheckInStats;
import pl.zsol.flights.api.FlightStats;
import pl.zsol.flights.api.FlightsApi;
import pl.zsol.reservations.api.ReservationStats;
import pl.zsol.reservations.api.ReservationsApi;
import pl.zsol.security.api.SecurityApi;
import pl.zsol.security.api.SecurityStats;
import pl.zsol.staff.api.StaffApi;
import pl.zsol.staff.api.StaffStats;

/**
 * Zbiera wskaźniki ze wszystkich modułów. Awaria jednego daje null tylko w jego miejscu.
 * Nie dodawaj tu @Transactional: błąd modułu we wspólnej transakcji unieważniłby także odczyty pozostałych.
 */
@Component
public class ModuleStats {

    private static final Logger log = LoggerFactory.getLogger(ModuleStats.class);

    private final FlightsApi flights;
    private final ReservationsApi reservations;
    private final CheckInApi checkIns;
    private final BaggageApi baggage;
    private final StaffApi staff;
    private final SecurityApi security;

    ModuleStats(FlightsApi flights, ReservationsApi reservations, CheckInApi checkIns, BaggageApi baggage,
            StaffApi staff, SecurityApi security) {
        this.flights = flights;
        this.reservations = reservations;
        this.checkIns = checkIns;
        this.baggage = baggage;
        this.staff = staff;
        this.security = security;
    }

    public record Snapshot(FlightStats flights, ReservationStats reservations, CheckInStats checkIns,
            BaggageStats baggage, StaffStats staff, SecurityStats security) {
    }

    public Snapshot collect(DateRange range) {
        var from = range.start();
        var to = range.end();
        return new Snapshot(
                orNull("flights", () -> flights.stats(from, to)),
                orNull("reservations", () -> reservations.stats(from, to)),
                orNull("checkin", () -> checkIns.stats(from, to)),
                orNull("baggage", () -> baggage.stats(from, to)),
                orNull("staff", staff::stats),
                orNull("security", () -> security.stats(from, to)));
    }

    public static <T> T orNull(String module, Supplier<T> call) {
        try {
            return call.get();
        } catch (RuntimeException e) {
            log.warn("Moduł {} nie zwrócił danych do panelu", module, e);
            return null;
        }
    }
}
