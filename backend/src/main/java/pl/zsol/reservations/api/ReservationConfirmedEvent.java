package pl.zsol.reservations.api;

import java.util.UUID;

/** M2 publikuje po opłaceniu rezerwacji. */
public record ReservationConfirmedEvent(UUID reservationId, UUID flightId) {
}
