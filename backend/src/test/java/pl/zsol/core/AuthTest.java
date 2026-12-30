package pl.zsol.core;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import pl.zsol.support.IntegrationTest;

class AuthTest extends IntegrationTest {

    @Test
    void sessionWorksUntilLogout() throws Exception {
        Cookie session = login("ATC@zsol.test", "Demo1234!").andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("ATC_CONTROLLER"))
                .andReturn().getResponse().getCookie("ZSOL_SESSION");

        mvc.perform(get("/api/v1/public/auth/me").cookie(session)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/public/auth/logout").cookie(session).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/public/auth/me").cookie(session)).andExpect(status().isNoContent());
    }

    @Test
    void wrongPasswordAndUnknownAccountLookTheSame() throws Exception {
        for (String email : new String[] {"atc@zsol.test", "nikt@zsol.test"}) {
            login(email, "zle-haslo").andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Nieprawidłowy e-mail lub hasło."));
        }
    }

    @Test
    void protectedAddressRequiresSession() throws Exception {
        mvc.perform(get("/api/v1/accounts")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/public/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
    }
}
