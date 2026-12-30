package pl.zsol.core.api;

import java.util.UUID;

/** Zlecanie powiadomień. Treść ustala moduł źródłowy, dostawą i ponowieniami zajmuje się CORE (WF-050). */
public interface NotificationApi {

    /**
     * Metoda nie rzuca błędu przy awarii dostawcy.
     *
     * @param eventKey klucz zdarzenia; ta sama para odbiorca i klucz daje jedno powiadomienie
     */
    void send(UUID recipientAccountId, String eventKey, String content);
}
