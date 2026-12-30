package pl.zsol.flights.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Kontrakt M1. Właściciel: Radosław Podgórski. */
public interface FlightsApi {

    Optional<FlightView> findFlight(UUID flightId);

    /** Loty na trasie w danym dniu (UTC), rosnąco po godzinie odlotu, bez odwołanych. */
    List<FlightView> searchFlights(String departureIata, String arrivalIata, LocalDate date);

    /** Loty z odlotem lub przylotem w przedziale [from, to), także odwołane. */
    List<FlightView> flightsBetween(Instant from, Instant to);

    List<ResourceView> resources(ResourceType type);

    List<AllocationView> activeAllocations(UUID flightId);

    /**
     * Przydziela bramkę lub stanowisko odprawy (używa M3).
     *
     * @throws pl.zsol.shared.error.ConflictException zasób zajęty lub niesprawny w tym czasie
     */
    AllocationView allocate(UUID flightId, UUID resourceId, Instant from, Instant to, UUID authorAccountId);

    /** Zwalnia przydział. Ponowne wywołanie nic nie zmienia. */
    void release(UUID allocationId, UUID authorAccountId);

    /**
     * Zgłoszenie z terminala. M1 przyjmuje tylko BOARDING i BOARDING_COMPLETED.
     *
     * @throws pl.zsol.shared.error.BusinessRuleException niedozwolone przejście statusu
     */
    FlightView reportBoarding(UUID flightId, FlightStatus newStatus, UUID authorAccountId);

    /** Loty z planowanym odlotem w przedziale [from, to). */
    FlightStats stats(Instant from, Instant to);
}
