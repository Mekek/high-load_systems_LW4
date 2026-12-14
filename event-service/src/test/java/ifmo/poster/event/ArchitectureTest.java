package ifmo.poster.event;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchTests;
import ifmo.poster.arch.CleanArchitectureRules;
import ifmo.poster.arch.StrictInPortRules;

@AnalyzeClasses(
        packages = "ifmo.poster.event",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureTest {

    @ArchTest
    static final ArchTests cleanArchitecture = ArchTests.in(CleanArchitectureRules.class);

    @ArchTest
    static final ArchTests strictInPorts = ArchTests.in(StrictInPortRules.class);
}