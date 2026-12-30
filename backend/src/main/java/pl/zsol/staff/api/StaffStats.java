package pl.zsol.staff.api;

/** Stan bieżący: pracownicy z aktywnym kontem, niezakończone zadania i otwarte usterki. */
public record StaffStats(long activeEmployees, long openTasks, long openFaults) {
}
