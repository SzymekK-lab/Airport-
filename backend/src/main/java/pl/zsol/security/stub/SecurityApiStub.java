package pl.zsol.security.stub;

import java.time.Instant;
import org.springframework.stereotype.Component;
import pl.zsol.security.api.SecurityApi;
import pl.zsol.security.api.SecurityStats;

/** ZAŚLEPKA. Właściciel M6 zastępuje ją prawdziwą usługą. */
@Component
class SecurityApiStub implements SecurityApi {

    @Override
    public SecurityStats stats(Instant from, Instant to) {
        return new SecurityStats(0, 0);
    }
}
