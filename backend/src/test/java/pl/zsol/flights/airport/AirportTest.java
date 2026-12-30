package pl.zsol.flights.airport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import pl.zsol.core.api.Role;
import pl.zsol.support.IntegrationTest;

/** WZÓR testu modułu: sukces, walidacja, konflikt i brak roli. */
class AirportTest extends IntegrationTest {

    @Test
    void controllerAddsAirportVisibleToEveryone() throws Exception {
        create(Role.ATC_CONTROLLER, "GDN").andExpect(status().isCreated());

        mvc.perform(get("/api/v1/public/airports")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.iata == 'GDN')].city").value("Gdańsk"));
    }

    @Test
    void invalidCodeIsReportedForField() throws Exception {
        create(Role.ATC_CONTROLLER, "gd").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.iata").exists());
    }

    @Test
    void duplicateCodeIsConflict() throws Exception {
        create(Role.ATC_CONTROLLER, "KRK").andExpect(status().isConflict());
    }

    @Test
    void passengerCannotAddAirport() throws Exception {
        create(Role.PASSENGER, "GDN").andExpect(status().isForbidden());
    }

    private ResultActions create(Role role, String iata) throws Exception {
        return mvc.perform(post("/api/v1/airports").with(as(role)).contentType(MediaType.APPLICATION_JSON).content("""
                {"iata": "%s", "name": "Lotnisko testowe", "city": "Gdańsk", "country": "Polska"}""".formatted(iata)));
    }
}
