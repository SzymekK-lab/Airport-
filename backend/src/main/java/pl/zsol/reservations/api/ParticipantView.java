package pl.zsol.reservations.api;

import java.time.LocalDate;
import java.util.UUID;

/** Uczestnik rezerwacji. Odprawa i bagaż wiążą się z participantId, nie z passengerId. */
public record ParticipantView(UUID participantId, UUID reservationId, UUID flightId, UUID passengerId,
        String firstName, String lastName, String documentNumber, LocalDate birthDate, TravelClass travelClass) {
}
