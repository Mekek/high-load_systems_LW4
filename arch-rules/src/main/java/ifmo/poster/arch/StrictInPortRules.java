package ifmo.poster.arch;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

public class StrictInPortRules {

    @ArchTest
    public static final ArchRule application_internals_should_not_be_accessed_by_adapters = classes()
            .that().resideInAPackage("..application..")
            .and().resideOutsideOfPackages("..application.port.in..", "..application.port.out..")
            .should().onlyBeAccessed().byClassesThat().resideInAnyPackage(
                    "..application..",
                    "..config.."
            );
}
