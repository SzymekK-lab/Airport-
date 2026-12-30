package pl.zsol.reservations.stub;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pl.zsol.reservations.api.ParticipantView;
import pl.zsol.reservations.api.ReservationStats;
import pl.zsol.reservations.api.ReservationStatus;
import pl.zsol.reservations.api.ReservationView;
import pl.zsol.reservations.api.ReservationsApi;
import pl.zsol.reservations.api.TravelClass;
import pl.zsol.shared.demo.DemoIds;

/** ZAŚLEPKA na danych demonstracyjnych. Właściciel M2 zastępuje ją prawdziwą usługą. */
@Component
class ReservationsApiStub implements ReservationsApi {

    private static final ReservationView DEMO = new ReservationView(DemoIds.RESERVATION, "DEMO01", DemoIds.FLIGHT_1,
            ReservationStatus.CONFIRMED, DemoIds.ACCOUNT_PASSENGER, List.of(
                    new ParticipantView(DemoIds.PARTICIPANT_1, DemoIds.RESERVATION, DemoIds.FLIGHT_1,
                            DemoIds.PASSENGER_1, "Anna", "Nowak", "TEST00001", LocalDate.of(1995, 5, 10),
                            TravelClass.ECONOMY),
                    new ParticipantView(DemoIds.PARTICIPANT_2, DemoIds.RESERVATION, DemoIds.FLIGHT_1,
                            DemoIds.PASSENGER_2, "Jan", "Nowak", "TEST00002", LocalDate.of(1993, 3, 21),
                            TravelClass.ECONOMY)));

    @Override
    public Optional<ReservationView> findReservation(UUID reservationId) {
        return Optional.of(DEMO).filter(r -> r.id().equals(reservationId));
    }

    @Override
    public Optional<ReservationView> findByPnr(String pnr, String lastName) {
        return Optional.of(DEMO).filter(r -> r.pnr().equalsIgnoreCase(pnr)
                && r.participants().stream().anyMatch(p -> p.lastName().equalsIgnoreCase(lastName)));
    }

    @Override
    public Optional<ParticipantView> findParticipant(UUID participantId) {
        return DEMO.participants().stream().filter(p -> p.participantId().equals(participantId)).findFirst();
    }

    @Override
    public List<ParticipantView> confirmedParticipants(UUID flightId) {
        return DEMO.flightId().equals(flightId) ? DEMO.participants() : List.of();
    }

    @Override
    public Optional<UUID> passengerIdOf(UUID accountId) {
        return DemoIds.ACCOUNT_PASSENGER.equals(accountId) ? Optional.of(DemoIds.PASSENGER_1) : Optional.empty();
    }

    @Override
    public boolean isBuyer(UUID reservationId, UUID accountId) {
        return DEMO.id().equals(reservationId) && DEMO.buyerAccountId().equals(accountId);
    }

    @Override
    public ReservationStats stats(Instant from, Instant to) {
        return new ReservationStats(1, 2, new BigDecimal("400.00"));
    }
}
