package pl.zsol.core.stub;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.NotificationApi;
import pl.zsol.core.api.SettingsApi;

/** ZAŚLEPKA. Właściciel CORE zastępuje ją prawdziwą implementacją i usuwa tę klasę. */
@Component
class CoreApiStub implements NotificationApi, AuditApi, SettingsApi {

    private static final Logger log = LoggerFactory.getLogger(CoreApiStub.class);

    @Override
    public void send(UUID recipientAccountId, String eventKey, String content) {
        log.info("[zaślepka] powiadomienie {} dla {}", eventKey, recipientAccountId);
    }

    @Override
    public void log(Level level, UUID accountId, String component, String kind, UUID objectId, String description) {
        log.info("[zaślepka] dziennik {} {} {} obiekt={}", level, component, kind, objectId);
    }

    @Override
    public String get(String key, String defaultValue) {
        return defaultValue;
    }
}
