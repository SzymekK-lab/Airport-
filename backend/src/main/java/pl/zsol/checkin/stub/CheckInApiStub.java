package pl.zsol.checkin.stub;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pl.zsol.checkin.api.CheckInApi;
import pl.zsol.checkin.api.CheckInStats;
import pl.zsol.checkin.api.CheckInStatus;
import pl.zsol.checkin.api.CheckInView;
import pl.zsol.shared.demo.DemoIds;

/** ZAŚLEPKA na danych demonstracyjnych. Właściciel M3 zastępuje ją prawdziwą usługą. */
@Component
class CheckInApiStub implements CheckInApi {

    @Override
    public Optional<CheckInView> findByParticipant(UUID participantId) {
        return DemoIds.PARTICIPANT_1.equals(participantId)
                ? Optional.of(new CheckInView(DemoIds.CHECK_IN, participantId, CheckInStatus.COMPLETED, "1A"))
                : Optional.empty();
    }

    @Override
    public long boardedCount(UUID flightId) {
        return 0;
    }

    @Override
    public CheckInStats stats(Instant from, Instant to) {
        return new CheckInStats(1, 0);
    }
}
