package pl.zsol.flights.airport;

import java.util.UUID;

record AirportResponse(UUID id, String iata, String name, String city, String country) {

    static AirportResponse of(AirportEntity a) {
        return new AirportResponse(a.getId(), a.getIata(), a.getName(), a.getCity(), a.getCountry());
    }
}
