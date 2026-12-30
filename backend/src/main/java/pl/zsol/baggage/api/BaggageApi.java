package pl.zsol.baggage.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Kontrakt M4. Właściciel: Kacper Madziar. */
public interface BaggageApi {

    Optional<BaggageView> findBaggage(UUID baggageId);

    List<BaggageView> baggageOf(UUID participantId);

    /** Bagaż zarejestrowany i operacje rozpoczęte w przedziale [from, to) oraz bieżąca liczba otwartych spraw. */
    BaggageStats stats(Instant from, Instant to);
}
