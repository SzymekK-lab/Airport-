package pl.zsol.flights.api;

import java.util.UUID;

/** @param terminalId null dla pasa, drogi kołowania i stanowiska postojowego */
public record ResourceView(UUID id, UUID terminalId, String code, ResourceType type) {
}
