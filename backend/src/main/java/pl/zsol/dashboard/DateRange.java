package pl.zsol.dashboard;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Dni kalendarzowe lotniska, oba końce włącznie. Kontrakty modułów dostają z niego przedział [start, end). */
public record DateRange(LocalDate from, LocalDate to) {

    public static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");

    public static DateRange lastDays(LocalDate today, int days) {
        return new DateRange(today.minusDays(days - 1L), today);
    }

    /** Początek pierwszego dnia. Przy zmianie czasu doba ma 23 lub 25 godzin, więc nie dodajemy tu godzin. */
    public Instant start() {
        return from.atStartOfDay(ZONE).toInstant();
    }

    /** Początek dnia po ostatnim dniu zakresu. */
    public Instant end() {
        return to.plusDays(1).atStartOfDay(ZONE).toInstant();
    }
}
