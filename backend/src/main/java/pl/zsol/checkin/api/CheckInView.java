package pl.zsol.checkin.api;

import java.util.UUID;

public record CheckInView(UUID id, UUID participantId, CheckInStatus status, String seatNumber) {
}
