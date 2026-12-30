package pl.zsol.staff.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Kontrakt M5. Właściciel: Daniel Ziobroń. */
public interface StaffApi {

    Optional<EmployeeView> findEmployee(UUID employeeId);

    Optional<EmployeeView> findEmployeeByAccount(UUID accountId);

    /** Pracownicy na zmianie przez cały przedział, bez nieobecności i kolidujących zadań. */
    List<EmployeeView> availableEmployees(String qualification, Instant from, Instant to);

    /** Tworzy zadanie PENDING i zwraca jego identyfikator. */
    UUID createTask(CreateTaskCommand command);

    /** Sprawny sprzęt danego typu. Zajętość w operacjach naziemnych sprawdza M4. */
    List<EquipmentView> workingEquipment(String type);

    /** Zasoby lotniska wyłączone z użycia przez otwartą usterkę. */
    Set<UUID> unavailableResourceIds();

    StaffStats stats();
}
