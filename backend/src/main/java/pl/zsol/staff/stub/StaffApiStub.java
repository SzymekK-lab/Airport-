package pl.zsol.staff.stub;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pl.zsol.shared.demo.DemoIds;
import pl.zsol.staff.api.CreateTaskCommand;
import pl.zsol.staff.api.EmployeeView;
import pl.zsol.staff.api.EquipmentView;
import pl.zsol.staff.api.StaffApi;
import pl.zsol.staff.api.StaffStats;

/** ZAŚLEPKA na danych demonstracyjnych, niczego nie zapisuje. Właściciel M5 zastępuje ją prawdziwą usługą. */
@Component
class StaffApiStub implements StaffApi {

    private static final List<EmployeeView> EMPLOYEES = List.of(
            employee(DemoIds.EMPLOYEE_CHECKIN, DemoIds.ACCOUNT_CHECKIN, "P003", "Olga", "Odprawa", "CHECKIN"),
            employee(DemoIds.EMPLOYEE_GROUND, DemoIds.ACCOUNT_GROUND, "P004", "Norbert", "Naziemny", "GROUND"),
            employee(DemoIds.EMPLOYEE_ATC, DemoIds.ACCOUNT_ATC, "P005", "Konrad", "Kontroler", "ATC"),
            employee(DemoIds.EMPLOYEE_TERMINAL, DemoIds.ACCOUNT_TERMINAL, "P006", "Teresa", "Terminal", "TERMINAL"),
            employee(DemoIds.EMPLOYEE_TECHNICIAN, DemoIds.ACCOUNT_TECHNICIAN, "P007", "Tomasz", "Techniczny",
                    "TECHNICAL"),
            employee(DemoIds.EMPLOYEE_SECURITY, DemoIds.ACCOUNT_SECURITY, "P008", "Beata", "Bezpieczna",
                    "SECURITY"));

    private static EmployeeView employee(UUID id, UUID accountId, String number, String firstName, String lastName,
            String qualification) {
        return new EmployeeView(id, accountId, number, firstName, lastName, "Specjalista", "Operacje",
                Set.of(qualification));
    }

    @Override
    public Optional<EmployeeView> findEmployee(UUID employeeId) {
        return EMPLOYEES.stream().filter(e -> e.id().equals(employeeId)).findFirst();
    }

    @Override
    public Optional<EmployeeView> findEmployeeByAccount(UUID accountId) {
        return EMPLOYEES.stream().filter(e -> e.accountId().equals(accountId)).findFirst();
    }

    @Override
    public List<EmployeeView> availableEmployees(String qualification, Instant from, Instant to) {
        return EMPLOYEES.stream().filter(e -> e.qualifications().contains(qualification)).toList();
    }

    @Override
    public UUID createTask(CreateTaskCommand command) {
        return UUID.randomUUID();
    }

    @Override
    public List<EquipmentView> workingEquipment(String type) {
        return "TUG".equals(type)
                ? List.of(new EquipmentView(DemoIds.EQUIPMENT_TUG, "TUG-01", "TUG", "Płyta postojowa"))
                : List.of();
    }

    @Override
    public Set<UUID> unavailableResourceIds() {
        return Set.of();
    }

    @Override
    public StaffStats stats() {
        return new StaffStats(EMPLOYEES.size(), 0, 0);
    }
}
