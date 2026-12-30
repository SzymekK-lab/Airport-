package pl.zsol.flights.airport;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.zsol.core.api.CurrentUser;

/** WZÓR: odczyt publiczny pod /public, zapis chroniony rolą. */
@RestController
class AirportController {

    private final AirportService airports;

    AirportController(AirportService airports) {
        this.airports = airports;
    }

    @GetMapping("/api/v1/public/airports")
    List<AirportResponse> list() {
        return airports.list();
    }

    @PostMapping("/api/v1/airports")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ATC_CONTROLLER')")
    AirportResponse create(@Valid @RequestBody CreateAirportRequest request,
            @AuthenticationPrincipal CurrentUser user) {
        return airports.create(request, user);
    }
}
