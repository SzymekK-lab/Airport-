package pl.zsol.staff.api;

import java.util.Set;
import java.util.UUID;

public record EmployeeView(UUID id, UUID accountId, String number, String firstName, String lastName,
        String position, String departmentName, Set<String> qualifications) {
}
