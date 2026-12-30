package pl.zsol.core.api;

import java.util.UUID;

/** Dziennik zdarzeń (WF-036). Nie przekazuj haseł, tokenów ani pełnych danych płatniczych. */
public interface AuditApi {

    enum Level { INFO, WARNING, ERROR }

    /**
     * @param accountId konto wykonujące operację albo null dla procesu systemowego
     * @param component nazwa modułu, np. "flights"
     * @param kind      rodzaj zdarzenia, np. "FLIGHT_STATUS_CHANGED"
     * @param objectId  obiekt, którego dotyczy wpis, albo null
     */
    void log(Level level, UUID accountId, String component, String kind, UUID objectId, String description);
}
