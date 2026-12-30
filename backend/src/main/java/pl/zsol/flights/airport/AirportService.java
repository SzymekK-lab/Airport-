package pl.zsol.flights.airport;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zsol.core.api.AuditApi;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.shared.error.ConflictException;

/** WZÓR: reguły i transakcja są w usłudze, nie w kontrolerze. */
@Service
class AirportService {

    private final AirportRepository airports;
    private final AuditApi audit;

    AirportService(AirportRepository airports, AuditApi audit) {
        this.airports = airports;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<AirportResponse> list() {
        return airports.findAllByOrderByCity().stream().map(AirportResponse::of).toList();
    }

    @Transactional
    public AirportResponse create(CreateAirportRequest request, CurrentUser author) {
        if (airports.existsByIata(request.iata())) {
            throw new ConflictException("Lotnisko o kodzie " + request.iata() + " już istnieje.");
        }
        var airport = airports.save(new AirportEntity(request.iata(), request.name(), request.city(),
                request.country()));
        audit.log(AuditApi.Level.INFO, author.accountId(), "flights", "AIRPORT_CREATED", airport.getId(),
                "Dodano lotnisko " + request.iata());
        return AirportResponse.of(airport);
    }
}
