package pl.zsol.flights.airport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

record CreateAirportRequest(
        @NotNull(message = "Podaj kod IATA.")
        @Pattern(regexp = "[A-Z]{3}", message = "Kod IATA to trzy wielkie litery.") String iata,
        @NotBlank(message = "Podaj nazwę.") String name,
        @NotBlank(message = "Podaj miasto.") String city,
        @NotBlank(message = "Podaj kraj.") String country) {
}
