package ifmo.poster.order;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.junit.ArchTests;
import ifmo.poster.arch.CleanArchitectureRules;

@AnalyzeClasses(
        packages = "ifmo.poster.order",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureTest {

    @ArchTest
    static final ArchTests cleanArchitecture = ArchTests.in(CleanArchitectureRules.class);
}
