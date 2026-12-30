package pl.zsol.reservations.api;

import java.util.List;
import java.util.UUID;

/** @param buyerAccountId konto nabywcy albo null */
public record ReservationView(UUID id, String pnr, UUID flightId, ReservationStatus status, UUID buyerAccountId,
        List<ParticipantView> participants) {
}
