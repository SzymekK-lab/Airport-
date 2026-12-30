package pl.zsol.baggage.stub;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pl.zsol.baggage.api.BaggageApi;
import pl.zsol.baggage.api.BaggageStats;
import pl.zsol.baggage.api.BaggageStatus;
import pl.zsol.baggage.api.BaggageView;
import pl.zsol.shared.demo.DemoIds;

/** ZAŚLEPKA na danych demonstracyjnych. Właściciel M4 zastępuje ją prawdziwą usługą. */
@Component
class BaggageApiStub implements BaggageApi {

    private static final BaggageView DEMO = new BaggageView(DemoIds.BAGGAGE, DemoIds.PARTICIPANT_1, "ZS00000001",
            BaggageStatus.TAGGED);

    @Override
    public Optional<BaggageView> findBaggage(UUID baggageId) {
        return Optional.of(DEMO).filter(b -> b.id().equals(baggageId));
    }

    @Override
    public List<BaggageView> baggageOf(UUID participantId) {
        return DEMO.participantId().equals(participantId) ? List.of(DEMO) : List.of();
    }

    @Override
    public BaggageStats stats(Instant from, Instant to) {
        return new BaggageStats(1, 0, 0);
    }
}
