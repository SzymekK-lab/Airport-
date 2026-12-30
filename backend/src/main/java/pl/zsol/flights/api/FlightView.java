package pl.zsol.flights.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Lot widziany przez inne moduły.
 *
 * @param aircraftId null, dopóki samolot nie jest przypisany
 * @param capacity   liczba miejsc samolotu, 0 bez samolotu
 */
public record FlightView(
        UUID id,
        String number,
        String airlineName,
        UUID aircraftId,
        int capacity,
        UUID departureAirportId,
        String departureIata,
        UUID arrivalAirportId,
        String arrivalIata,
        Instant departureAt,
        Instant arrivalAt,
        FlightStatus status) {
}
