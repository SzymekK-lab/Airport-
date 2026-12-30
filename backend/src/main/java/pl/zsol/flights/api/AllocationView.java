package pl.zsol.flights.api;

import java.time.Instant;
import java.util.UUID;

/** Aktywny przydział zasobu do lotu. */
public record AllocationView(UUID id, UUID flightId, ResourceView resource, Instant fromAt, Instant toAt) {
}
