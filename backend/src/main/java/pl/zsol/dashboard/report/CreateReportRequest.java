package pl.zsol.dashboard.report;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import pl.zsol.flights.api.FlightStatus;

/**
 * @param from         pierwszy dzień, pomijany w raporcie stanu bieżącego
 * @param to           ostatni dzień, włącznie
 * @param flightStatus filtr raportu lotów, null oznacza wszystkie
 */
record CreateReportRequest(
        @NotNull(message = "Wybierz rodzaj raportu.") ReportType type,
        LocalDate from,
        LocalDate to,
        FlightStatus flightStatus) {
}
