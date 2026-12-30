package pl.zsol.dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DateRangeTest {

    @Test
    void dayStartsAtMidnightInWarsaw() {
        LocalDate day = LocalDate.of(2027, 1, 15);
        var range = new DateRange(day, day);

        assertThat(range.start()).isEqualTo(Instant.parse("2027-01-14T23:00:00Z"));
        assertThat(range.end()).isEqualTo(Instant.parse("2027-01-15T23:00:00Z"));
    }

    @Test
    void dayOfClockChangeHasDifferentLength() {
        LocalDate spring = LocalDate.of(2027, 3, 28);
        LocalDate autumn = LocalDate.of(2027, 10, 31);

        assertThat(length(new DateRange(spring, spring))).isEqualTo(Duration.ofHours(23));
        assertThat(length(new DateRange(autumn, autumn))).isEqualTo(Duration.ofHours(25));
    }

    @Test
    void lastDaysIncludeToday() {
        LocalDate today = LocalDate.of(2027, 1, 3);

        assertThat(DateRange.lastDays(today, 1)).isEqualTo(new DateRange(today, today));
        assertThat(DateRange.lastDays(today, 7)).isEqualTo(new DateRange(LocalDate.of(2026, 12, 28), today));
    }

    private static Duration length(DateRange range) {
        return Duration.between(range.start(), range.end());
    }
}
