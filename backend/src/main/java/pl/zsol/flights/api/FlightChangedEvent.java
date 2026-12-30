package pl.zsol.flights.api;

import java.time.Instant;
import java.util.UUID;

/** M1 publikuje po każdej zmianie statusu lub czasu lotu, także po odwołaniu. */
public record FlightChangedEvent(UUID flightId, String flightNumber, FlightStatus oldStatus, FlightStatus newStatus,
        Instant departureAt, Instant arrivalAt) {
}
