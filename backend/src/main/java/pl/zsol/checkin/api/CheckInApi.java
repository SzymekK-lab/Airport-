package pl.zsol.checkin.api;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Kontrakt M3. Właściciel: Paweł Śmietana. */
public interface CheckInApi {

    Optional<CheckInView> findByParticipant(UUID participantId);

    /** Liczba osób, które weszły na pokład lotu. */
    long boardedCount(UUID flightId);

    /** Odprawy i wejścia zapisane w przedziale [from, to). */
    CheckInStats stats(Instant from, Instant to);
}
