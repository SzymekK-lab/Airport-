package pl.zsol.core.stub;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.zsol.core.api.NotificationApi;

/** ZAŚLEPKA. Właściciel CORE zastępuje ją prawdziwą implementacją i usuwa tę klasę. */
@Component
class CoreApiStub implements NotificationApi {

    private static final Logger log = LoggerFactory.getLogger(CoreApiStub.class);

    @Override
    public void send(UUID recipientAccountId, String eventKey, String content) {
        log.info("[zaślepka] powiadomienie {} dla {}", eventKey, recipientAccountId);
    }
}
