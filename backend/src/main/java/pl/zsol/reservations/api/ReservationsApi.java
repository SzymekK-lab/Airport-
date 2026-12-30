package pl.zsol.reservations.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Kontrakt M2. Właściciel: Kacper Putyra. */
public interface ReservationsApi {

    Optional<ReservationView> findReservation(UUID reservationId);

    /** PNR i nazwisko dowolnego uczestnika, bez rozróżniania wielkości liter. */
    Optional<ReservationView> findByPnr(String pnr, String lastName);

    Optional<ParticipantView> findParticipant(UUID participantId);

    /** Uczestnicy rezerwacji CONFIRMED na dany lot. */
    List<ParticipantView> confirmedParticipants(UUID flightId);

    /** Profil pasażera powiązany z kontem. */
    Optional<UUID> passengerIdOf(UUID accountId);

    /** Czy konto jest nabywcą rezerwacji. Używaj przed pokazaniem danych pasażerowi. */
    boolean isBuyer(UUID reservationId, UUID accountId);

    /** Rezerwacje utworzone w przedziale [from, to). */
    ReservationStats stats(Instant from, Instant to);
}
