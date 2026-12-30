package pl.zsol.checkin.api;

import java.util.UUID;

/** M3 publikuje po zakończeniu odprawy uczestnika. */
public record CheckInCompletedEvent(UUID checkInId, UUID participantId, UUID flightId) {
}
