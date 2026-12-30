package pl.zsol.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Numer kończy się numerem modułu, więc dwie osoby nie utworzą tej samej wersji migracji. */
class MigrationConventionsTest {

    private static final Map<String, Integer> MODULE_NUMBERS = Map.of(
            "flights", 1, "reservations", 2, "checkin", 3, "baggage", 4,
            "staff", 5, "security", 6, "core", 7, "dashboard", 8);

    @Test
    void migrationNamesContainModuleNumber() throws IOException {
        Path root = Path.of("src/main/resources/db/migration");
        List<String> errors = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(f -> f.toString().endsWith(".sql")).forEach(file -> {
                String module = root.relativize(file).getName(0).toString();
                String name = file.getFileName().toString();
                if (!module.equals("base")
                        && !name.matches("V20\\d{10}_" + MODULE_NUMBERS.get(module) + "__[a-z0-9_]+\\.sql")) {
                    errors.add(root.relativize(file).toString());
                }
            });
        }
        assertThat(errors).as("Nazwa: V<RRRRMMDDGGMM>_<numer modułu>__<opis>.sql").isEmpty();
    }
}
