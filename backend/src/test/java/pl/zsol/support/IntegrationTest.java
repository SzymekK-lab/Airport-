package pl.zsol.support;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pl.zsol.core.api.CurrentUser;
import pl.zsol.core.api.Role;
import pl.zsol.shared.demo.DemoIds;

/**
 * Baza testów modułu: pełna aplikacja i prawdziwy PostgreSQL z danymi demonstracyjnymi.
 * Każdy test działa w transakcji, która jest wycofywana. Wymaga uruchomionego Dockera.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class IntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mvc;

    /** Żądanie konta demonstracyjnego z daną rolą, razem z tokenem CSRF. */
    protected static RequestPostProcessor as(Role role) {
        return as(role, accountOf(role));
    }

    protected static RequestPostProcessor as(Role role, UUID accountId) {
        var user = new CurrentUser(accountId, role + "@zsol.test", "Test", "Test", Set.of(role));
        var authentication = UsernamePasswordAuthenticationToken.authenticated(user, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        return request -> SecurityMockMvcRequestPostProcessors.csrf().postProcessRequest(
                SecurityMockMvcRequestPostProcessors.authentication(authentication).postProcessRequest(request));
    }

    private static UUID accountOf(Role role) {
        return switch (role) {
            case PASSENGER -> DemoIds.ACCOUNT_PASSENGER;
            case CHECKIN_AGENT -> DemoIds.ACCOUNT_CHECKIN;
            case GROUND_HANDLER -> DemoIds.ACCOUNT_GROUND;
            case ATC_CONTROLLER -> DemoIds.ACCOUNT_ATC;
            case TERMINAL_AGENT -> DemoIds.ACCOUNT_TERMINAL;
            case TECHNICIAN -> DemoIds.ACCOUNT_TECHNICIAN;
            case SECURITY_OFFICER -> DemoIds.ACCOUNT_SECURITY;
            case ADMINISTRATION -> DemoIds.ACCOUNT_ADMINISTRATION;
            case DIRECTOR -> DemoIds.ACCOUNT_DIRECTOR;
            case SYSTEM_ADMIN -> DemoIds.ACCOUNT_ADMIN;
        };
    }
}
