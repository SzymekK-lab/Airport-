package pl.zsol.dashboard.report;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import org.springframework.stereotype.Component;
import pl.zsol.dashboard.DateRange;
import pl.zsol.dashboard.ModuleStats;
import pl.zsol.flights.api.FlightStatus;
import pl.zsol.flights.api.FlightView;
import pl.zsol.flights.api.FlightsApi;
import pl.zsol.reservations.api.ReservationsApi;
import pl.zsol.security.api.SecurityApi;
import pl.zsol.staff.api.StaffApi;

/** Układa dane z kontraktów w tabelę. Niczego nie zapisuje. */
@Component
class ReportGenerator {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(DateRange.ZONE);
    private static final String NO_DATA = "brak danych";

    private final FlightsApi flights;
    private final ReservationsApi reservations;
    private final StaffApi staff;
    private final SecurityApi security;
    private final ModuleStats stats;

    ReportGenerator(FlightsApi flights, ReservationsApi reservations, StaffApi staff, SecurityApi security,
            ModuleStats stats) {
        this.flights = flights;
        this.reservations = reservations;
        this.staff = staff;
        this.security = security;
        this.stats = stats;
    }

    ReportContent generate(ReportType type, DateRange range, FlightStatus flightStatus) {
        return switch (type) {
            case FLIGHTS -> flights(range, flightStatus);
            case RESERVATIONS -> reservations(range);
            case OPERATIONS -> operations(range);
            case FAULTS -> faults();
            case INCIDENTS -> incidents(range);
        };
    }

    private ReportContent flights(DateRange range, FlightStatus status) {
        List<FlightView> found = flights.flightsBetween(range.start(), range.end()).stream()
                .filter(f -> status == null || f.status() == status)
                .sorted(Comparator.comparing(FlightView::departureAt).thenComparing(FlightView::number))
                .toList();
        var rows = found.stream()
                .map(f -> List.of(f.number(), f.airlineName(), f.departureIata() + " – " + f.arrivalIata(),
                        dateTime(f.departureAt()), dateTime(f.arrivalAt()), statusName(f.status())))
                .toList();
        return new ReportContent(List.of("Lot", "Linia", "Trasa", "Odlot", "Przylot", "Status"), rows,
                List.of(total("Opóźnione", count(found, FlightStatus.DELAYED)),
                        total("Odwołane", count(found, FlightStatus.CANCELLED))),
                "Loty z odlotem lub przylotem w wybranym okresie. Pulpit liczy tylko odloty.");
    }

    private ReportContent reservations(DateRange range) {
        List<List<String>> rows = new ArrayList<>();
        long count = 0;
        long passengers = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (LocalDate day : days(range)) {
            var one = new DateRange(day, day);
            var s = reservations.stats(one.start(), one.end());
            rows.add(List.of(DATE.format(day), number(s.reservations()), number(s.passengers()),
                    money(s.revenue())));
            count += s.reservations();
            passengers += s.passengers();
            revenue = revenue.add(s.revenue());
        }
        return new ReportContent(List.of("Dzień", "Rezerwacje", "Pasażerowie", "Przychód (PLN)"), rows,
                List.of(total("Rezerwacje razem", count), total("Pasażerowie razem", passengers),
                        new ReportContent.Total("Przychód razem (PLN)", money(revenue))),
                "Rezerwacje według dnia utworzenia.");
    }

    private ReportContent operations(DateRange range) {
        var s = stats.collect(range);
        List<List<String>> rows = new ArrayList<>();
        rows.add(row("Loty", "Zaplanowane odloty", s.flights(), f -> number(f.flights())));
        rows.add(row("Loty", "Opóźnione", s.flights(), f -> number(f.delayed())));
        rows.add(row("Loty", "Odwołane", s.flights(), f -> number(f.cancelled())));
        rows.add(row("Sprzedaż", "Rezerwacje", s.reservations(), r -> number(r.reservations())));
        rows.add(row("Sprzedaż", "Pasażerowie", s.reservations(), r -> number(r.passengers())));
        rows.add(row("Sprzedaż", "Przychód (PLN)", s.reservations(), r -> money(r.revenue())));
        rows.add(row("Odprawa", "Odprawy", s.checkIns(), c -> number(c.checkIns())));
        rows.add(row("Odprawa", "Wejścia na pokład", s.checkIns(), c -> number(c.boarded())));
        rows.add(row("Bagaż", "Zarejestrowany bagaż", s.baggage(), b -> number(b.baggage())));
        rows.add(row("Bagaż", "Operacje naziemne", s.baggage(), b -> number(b.groundOperations())));
        rows.add(row("Bagaż", "Otwarte sprawy (teraz)", s.baggage(), b -> number(b.openCases())));
        rows.add(row("Personel", "Aktywni pracownicy (teraz)", s.staff(), p -> number(p.activeEmployees())));
        rows.add(row("Personel", "Niezakończone zadania (teraz)", s.staff(), p -> number(p.openTasks())));
        rows.add(row("Personel", "Otwarte usterki (teraz)", s.staff(), p -> number(p.openFaults())));
        rows.add(row("Bezpieczeństwo", "Zgłoszone incydenty", s.security(), i -> number(i.incidents())));
        rows.add(row("Bezpieczeństwo", "Otwarte incydenty (teraz)", s.security(), i -> number(i.openIncidents())));
        return new ReportContent(List.of("Obszar", "Wskaźnik", "Wartość"), rows, List.of(),
                "Pozycje z dopiskiem „teraz” pokazują stan z chwili utworzenia raportu.");
    }

    private ReportContent faults() {
        var s = staff.stats();
        return new ReportContent(List.of("Wskaźnik", "Wartość"),
                List.of(List.of("Otwarte usterki", number(s.openFaults())),
                        List.of("Niezakończone zadania", number(s.openTasks()))),
                List.of(), "Stan z chwili utworzenia raportu.");
    }

    private ReportContent incidents(DateRange range) {
        List<List<String>> rows = new ArrayList<>();
        long count = 0;
        for (LocalDate day : days(range)) {
            var one = new DateRange(day, day);
            long incidents = security.stats(one.start(), one.end()).incidents();
            rows.add(List.of(DATE.format(day), number(incidents)));
            count += incidents;
        }
        return new ReportContent(List.of("Dzień", "Zgłoszone incydenty"), rows,
                List.of(total("Zgłoszone razem", count),
                        total("Niezamknięte teraz", security.stats(range.start(), range.end()).openIncidents())),
                "Incydenty według dnia zgłoszenia.");
    }

    private static List<LocalDate> days(DateRange range) {
        return range.from().datesUntil(range.to().plusDays(1)).toList();
    }

    private static <S> List<String> row(String area, String label, S stats, Function<S, String> value) {
        return List.of(area, label, stats == null ? NO_DATA : value.apply(stats));
    }

    private static long count(List<FlightView> flights, FlightStatus status) {
        return flights.stream().filter(f -> f.status() == status).count();
    }

    private static ReportContent.Total total(String label, long value) {
        return new ReportContent.Total(label, number(value));
    }

    private static String number(long value) {
        return Long.toString(value);
    }

    /** Przecinek i brak odstępów: polski Excel odczyta to jako liczbę. */
    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    private static String dateTime(Instant time) {
        return DATE_TIME.format(time);
    }

    static String statusName(FlightStatus status) {
        return switch (status) {
            case SCHEDULED -> "Planowany";
            case DELAYED -> "Opóźniony";
            case BOARDING -> "Wejście na pokład";
            case BOARDING_COMPLETED -> "Zakończono wejście";
            case DEPARTED -> "Odleciał";
            case ARRIVED -> "Wylądował";
            case CANCELLED -> "Odwołany";
        };
    }
}
