package pl.zsol.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import pl.zsol.support.IntegrationTest;

/** Każdy moduł ma własne adresy, a każdy adres poza /public ma jawnie podaną rolę. */
class EndpointConventionsTest extends IntegrationTest {

    /** Pierwszy segment po /api/v1/ albo /api/v1/public/. */
    private static final Map<String, List<String>> PATHS = Map.of(
            "core", List.of("auth", "accounts", "roles", "settings", "audit-events", "notifications"),
            "flights", List.of("flights", "airlines", "aircraft", "airports", "resources", "resource-allocations",
                    "atc-clearances"),
            "reservations", List.of("reservations", "passengers", "payments", "tickets", "offers"),
            "checkin", List.of("check-ins", "boarding-passes", "boardings", "seats", "gates", "checkin-desks",
                    "terminals", "passenger-flows", "fids"),
            "baggage", List.of("baggage", "baggage-cases", "ground-operations"),
            "staff", List.of("employees", "departments", "work-schedules", "assignments", "tasks", "equipment",
                    "faults", "inspections", "cleaning"),
            "security", List.of("incidents", "access-permissions", "airport-services", "service-orders", "parking",
                    "complaints", "lost-items"),
            "dashboard", List.of("dashboard", "reports"));

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping mapping;

    @Test
    void endpointsFollowConventions() {
        List<String> errors = new ArrayList<>();
        mapping.getHandlerMethods().forEach((info, method) -> {
            if (!method.getBeanType().getPackageName().startsWith("pl.zsol.")) {
                return;
            }
            String module = method.getBeanType().getPackageName().split("\\.")[2];
            for (String path : info.getPatternValues()) {
                boolean open = path.startsWith("/api/v1/public/");
                String rest = path.replaceFirst("^/api/v1/(public/)?", "");
                if (rest.equals(path) || !PATHS.getOrDefault(module, List.of()).contains(rest.split("/")[0])) {
                    errors.add(path + " nie należy do modułu " + module);
                }
                boolean secured = AnnotatedElementUtils.hasAnnotation(method.getMethod(), PreAuthorize.class)
                        || AnnotatedElementUtils.hasAnnotation(method.getBeanType(), PreAuthorize.class);
                if (!open && !secured) {
                    errors.add(path + " nie ma @PreAuthorize");
                }
            }
        });
        assertThat(errors).isEmpty();
    }
}
