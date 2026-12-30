package pl.zsol.staff.api;

import java.util.UUID;

/** M5 publikuje po zmianie statusu zadania. M4 aktualizuje operację, jeśli operationId nie jest null. */
public record TaskStatusChangedEvent(UUID taskId, UUID operationId, TaskStatus status) {
}
