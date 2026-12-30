package pl.zsol.flights.airport;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface AirportRepository extends JpaRepository<AirportEntity, UUID> {

    List<AirportEntity> findAllByOrderByCity();

    boolean existsByIata(String iata);
}
