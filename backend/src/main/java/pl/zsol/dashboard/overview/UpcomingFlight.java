package pl.zsol.dashboard.overview;

import java.time.Instant;
import java.util.UUID;
import pl.zsol.flights.api.FlightStatus;
import pl.zsol.flights.api.FlightView;

record UpcomingFlight(UUID id, String number, String departureIata, String arrivalIata, Instant departureAt,
        FlightStatus status) {

    static UpcomingFlight of(FlightView f) {
        return new UpcomingFlight(f.id(), f.number(), f.departureIata(), f.arrivalIata(), f.departureAt(),
                f.status());
    }
}
