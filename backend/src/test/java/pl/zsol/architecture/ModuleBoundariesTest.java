package pl.zsol.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Pilnuje granic modułów. Zmiana tego pliku wymaga zgody kierownika. */
class ModuleBoundariesTest {

    /** Kto może wstrzyknąć czyj interfejs *Api. Kierunki nie tworzą pętli, więc aplikacja zawsze wstanie. */
    private static final Map<String, Set<String>> ALLOWED_APIS = Map.of(
            "core", Set.of(),
            "staff", Set.of("core"),
            "flights", Set.of("core", "staff"),
            "reservations", Set.of("core", "flights"),
            "checkin", Set.of("core", "flights", "reservations", "staff"),
            "baggage", Set.of("core", "flights", "reservations", "checkin", "staff"),
            "security", Set.of("core", "flights", "reservations", "checkin", "baggage", "staff"),
            "dashboard", Set.of("core", "flights", "reservations", "checkin", "baggage", "staff", "security"));

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages("pl.zsol");

    @Test
    void modulesUseOnlyApiPackagesOfOtherModules() {
        for (String module : ALLOWED_APIS.keySet()) {
            noClasses().that().resideInAPackage("pl.zsol." + module + "..")
                    .should().dependOnClassesThat(describe("wewnętrzne klasy innego modułu", target -> {
                        String owner = moduleOf(target);
                        return owner != null && !owner.equals(module) && !owner.equals("shared")
                                && !target.getPackageName().equals("pl.zsol." + owner + ".api");
                    }))
                    .allowEmptyShould(true).check(CLASSES);
        }
    }

    @Test
    void apiInterfacesAreInjectedOnlyInAllowedDirections() {
        ALLOWED_APIS.forEach((module, allowed) -> noClasses()
                .that().resideInAPackage("pl.zsol." + module + "..")
                .should().dependOnClassesThat(describe("interfejs Api spoza listy " + allowed, target -> {
                    String owner = moduleOf(target);
                    return owner != null && !owner.equals(module) && !allowed.contains(owner)
                            && target.isInterface() && target.getSimpleName().endsWith("Api");
                }))
                .allowEmptyShould(true).check(CLASSES));
    }

    @Test
    void sharedDoesNotDependOnModules() {
        noClasses().that().resideInAPackage("pl.zsol.shared..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ALLOWED_APIS.keySet().stream().map(m -> "pl.zsol." + m + "..").toArray(String[]::new))
                .check(CLASSES);
    }

    @Test
    void everyClassBelongsToKnownModule() {
        List<String> unknown = CLASSES.stream().filter(c -> !c.getPackageName().equals("pl.zsol"))
                .filter(c -> !"shared".equals(moduleOf(c)) && !ALLOWED_APIS.containsKey(moduleOf(c)))
                .map(JavaClass::getName).toList();
        org.assertj.core.api.Assertions.assertThat(unknown).isEmpty();
    }

    private static String moduleOf(JavaClass type) {
        String[] parts = type.getPackageName().split("\\.");
        return parts.length > 2 && type.getPackageName().startsWith("pl.zsol.") ? parts[2] : null;
    }
}
