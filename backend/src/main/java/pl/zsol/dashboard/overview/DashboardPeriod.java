package pl.zsol.dashboard.overview;

import java.time.LocalDate;
import pl.zsol.dashboard.DateRange;

/** Okres na pulpicie. Ostatnim dniem zawsze jest dzisiaj. */
enum DashboardPeriod {
    TODAY(1), LAST_7_DAYS(7), LAST_30_DAYS(30);

    private final int days;

    DashboardPeriod(int days) {
        this.days = days;
    }

    DateRange endingOn(LocalDate today) {
        return DateRange.lastDays(today, days);
    }
}
