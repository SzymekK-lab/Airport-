package pl.zsol.reservations.api;

import java.util.List;
import java.util.UUID;

/** M2 publikuje po anulowaniu lub wygaśnięciu. M3 zwalnia fotele i unieważnia karty. */
public record ReservationClosedEvent(UUID reservationId, UUID flightId, ReservationStatus status,
        List<UUID> participantIds) {
}
