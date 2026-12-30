package pl.zsol.flights.airport;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** WZÓR: encja odpowiada tabeli z migracji i nie wychodzi poza swój moduł. */
@Entity
@Table(schema = "flights", name = "airport")
class AirportEntity {

    @Id
    private UUID id;
    private String iata;
    private String name;
    private String city;
    private String country;

    protected AirportEntity() {
    }

    AirportEntity(String iata, String name, String city, String country) {
        this.id = UUID.randomUUID();
        this.iata = iata;
        this.name = name;
        this.city = city;
        this.country = country;
    }

    UUID getId() {
        return id;
    }

    String getIata() {
        return iata;
    }

    String getName() {
        return name;
    }

    String getCity() {
        return city;
    }

    String getCountry() {
        return country;
    }
}
