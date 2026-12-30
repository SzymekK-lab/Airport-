package pl.zsol.baggage.api;

import java.util.UUID;

/** @param tagCode null przed nadaniem etykiety */
public record BaggageView(UUID id, UUID participantId, String tagCode, BaggageStatus status) {
}
