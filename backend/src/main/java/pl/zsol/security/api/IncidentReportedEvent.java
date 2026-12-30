package pl.zsol.security.api;

import java.util.UUID;

/**
 * Zgłoszenie incydentu z innego modułu (M1, M3, M4, M5). Publikuje je moduł, który zauważył zdarzenie,
 * a M6 nasłuchuje i tworzy incydent. Pola flightId, passengerId i resourceId mogą być null.
 */
public record IncidentReportedEvent(UUID reporterEmployeeId, String category, String description,
        UUID flightId, UUID passengerId, UUID resourceId) {
}
