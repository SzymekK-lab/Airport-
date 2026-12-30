package pl.zsol.dashboard.report;

import java.util.Set;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.core.api.Role;

/** Rodzaj raportu razem z rolami, które mogą go tworzyć (WF-038). */
enum ReportType {
    FLIGHTS("Loty", "loty", true, true, Role.DIRECTOR, Role.ADMINISTRATION),
    RESERVATIONS("Rezerwacje dzień po dniu", "rezerwacje", true, false, Role.DIRECTOR, Role.ADMINISTRATION),
    OPERATIONS("Zestawienie operacyjne", "operacje", true, false, Role.DIRECTOR, Role.ADMINISTRATION),
    FAULTS("Usterki i zadania: stan bieżący", "usterki", false, false, Role.TECHNICIAN),
    INCIDENTS("Incydenty dzień po dniu", "incydenty", true, false, Role.SECURITY_OFFICER);

    private final String title;
    private final String slug;
    private final boolean periodic;
    private final boolean flightStatusFilter;
    private final Set<Role> roles;

    ReportType(String title, String slug, boolean periodic, boolean flightStatusFilter, Role... roles) {
        this.title = title;
        this.slug = slug;
        this.periodic = periodic;
        this.flightStatusFilter = flightStatusFilter;
        this.roles = Set.of(roles);
    }

    String title() {
        return title;
    }

    /** Część nazwy pliku, bez polskich znaków. */
    String slug() {
        return slug;
    }

    /** Fałsz oznacza stan bieżący: kontrakt modułu nie przyjmuje okresu. */
    boolean periodic() {
        return periodic;
    }

    boolean flightStatusFilter() {
        return flightStatusFilter;
    }

    boolean allowedFor(CurrentUser user) {
        return roles.stream().anyMatch(user::hasRole);
    }
}
