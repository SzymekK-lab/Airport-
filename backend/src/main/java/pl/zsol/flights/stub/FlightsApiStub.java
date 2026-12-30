package pl.zsol.flights.stub;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pl.zsol.flights.api.AllocationView;
import pl.zsol.flights.api.FlightStats;
import pl.zsol.flights.api.FlightStatus;
import pl.zsol.flights.api.FlightView;
import pl.zsol.flights.api.FlightsApi;
import pl.zsol.flights.api.ResourceType;
import pl.zsol.flights.api.ResourceView;
import pl.zsol.shared.demo.DemoIds;
import pl.zsol.shared.error.NotFoundException;

/** ZAŚLEPKA na danych demonstracyjnych, niczego nie zapisuje. Właściciel M1 zastępuje ją prawdziwą usługą. */
@Component
class FlightsApiStub implements FlightsApi {

    private static final List<ResourceView> RESOURCES = List.of(
            new ResourceView(DemoIds.GATE_A1, DemoIds.TERMINAL, "A1", ResourceType.GATE),
            new ResourceView(DemoIds.GATE_A2, DemoIds.TERMINAL, "A2", ResourceType.GATE),
            new ResourceView(DemoIds.RUNWAY, null, "07/25", ResourceType.RUNWAY),
            new ResourceView(DemoIds.CHECKIN_DESK, DemoIds.TERMINAL, "C01", ResourceType.CHECKIN_DESK),
            new ResourceView(DemoIds.PARKING_STAND, null, "S01", ResourceType.PARKING_STAND));

    private final List<FlightView> flights;

    FlightsApiStub(Clock clock) {
        Instant today = clock.instant().truncatedTo(ChronoUnit.DAYS);
        Instant first = today.plus(Duration.ofHours(24 + 10));
        Instant second = today.plus(Duration.ofHours(7 * 24 + 14));
        flights = List.of(
                new FlightView(DemoIds.FLIGHT_1, "ZS101", "ZSOL Air", DemoIds.AIRCRAFT_1, 12, DemoIds.AIRPORT_KRK,
                        "KRK", DemoIds.AIRPORT_WAW, "WAW", first, first.plus(Duration.ofHours(1)),
                        FlightStatus.SCHEDULED),
                new FlightView(DemoIds.FLIGHT_2, "ZS202", "ZSOL Air", DemoIds.AIRCRAFT_2, 12, DemoIds.AIRPORT_KRK,
                        "KRK", DemoIds.AIRPORT_LHR, "LHR", second, second.plus(Duration.ofHours(3)),
                        FlightStatus.SCHEDULED));
    }

    @Override
    public Optional<FlightView> findFlight(UUID flightId) {
        return flights.stream().filter(f -> f.id().equals(flightId)).findFirst();
    }

    @Override
    public List<FlightView> searchFlights(String departureIata, String arrivalIata, LocalDate date) {
        return flights.stream()
                .filter(f -> f.departureIata().equals(departureIata) && f.arrivalIata().equals(arrivalIata)
                        && f.departureAt().toString().startsWith(date.toString()))
                .toList();
    }

    @Override
    public List<FlightView> flightsBetween(Instant from, Instant to) {
        return flights.stream().filter(f -> within(f.departureAt(), from, to) || within(f.arrivalAt(), from, to))
                .toList();
    }

    @Override
    public List<ResourceView> resources(ResourceType type) {
        return RESOURCES.stream().filter(r -> r.type() == type).toList();
    }

    @Override
    public List<AllocationView> activeAllocations(UUID flightId) {
        return findFlight(flightId).filter(f -> f.id().equals(DemoIds.FLIGHT_1))
                .map(f -> List.of(new AllocationView(new UUID(0, 1), f.id(), RESOURCES.getFirst(),
                        f.departureAt().minus(Duration.ofHours(1)), f.departureAt())))
                .orElse(List.of());
    }

    @Override
    public AllocationView allocate(UUID flightId, UUID resourceId, Instant from, Instant to, UUID authorAccountId) {
        ResourceView resource = RESOURCES.stream().filter(r -> r.id().equals(resourceId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Nie znaleziono zasobu."));
        return new AllocationView(UUID.randomUUID(), flightId, resource, from, to);
    }

    @Override
    public void release(UUID allocationId, UUID authorAccountId) {
        // Zaślepka nie przechowuje przydziałów
    }

    @Override
    public FlightView reportBoarding(UUID flightId, FlightStatus newStatus, UUID authorAccountId) {
        FlightView f = findFlight(flightId).orElseThrow(() -> new NotFoundException("Nie znaleziono lotu."));
        return new FlightView(f.id(), f.number(), f.airlineName(), f.aircraftId(), f.capacity(),
                f.departureAirportId(), f.departureIata(), f.arrivalAirportId(), f.arrivalIata(),
                f.departureAt(), f.arrivalAt(), newStatus);
    }

    @Override
    public FlightStats stats(Instant from, Instant to) {
        return new FlightStats(flights.stream().filter(f -> within(f.departureAt(), from, to)).count(), 0, 0);
    }

    private static boolean within(Instant time, Instant from, Instant to) {
        return !time.isBefore(from) && time.isBefore(to);
    }
}
