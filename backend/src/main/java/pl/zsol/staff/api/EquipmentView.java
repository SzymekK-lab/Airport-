package pl.zsol.staff.api;

import java.util.UUID;

public record EquipmentView(UUID id, String code, String type, String location) {
}
