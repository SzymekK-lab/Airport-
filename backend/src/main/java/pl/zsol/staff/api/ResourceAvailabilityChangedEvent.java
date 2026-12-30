package pl.zsol.staff.api;

import java.util.UUID;

/** M5 publikuje, gdy usterka wyłącza zasób z użycia albo naprawa go przywraca. Reaguje M1. */
public record ResourceAvailabilityChangedEvent(UUID resourceId, boolean available, String reason) {
}
