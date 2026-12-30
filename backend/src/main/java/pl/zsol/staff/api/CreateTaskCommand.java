package pl.zsol.staff.api;

import java.time.Instant;
import java.util.UUID;

/** @param operationId operacja naziemna M4 albo null */
public record CreateTaskCommand(UUID operationId, String type, String zone, Instant dueAt, String description) {
}
