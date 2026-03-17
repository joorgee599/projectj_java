package com.projectj.projectj_java.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(packages = "com.projectj.projectj_java.app", importOptions = ImportOption.DoNotIncludeTests.class)
public class HexagonalArchitectureTest {

    @ArchTest
    void hexagonal_architecture_is_respected(com.tngtech.archunit.core.domain.JavaClasses importedClasses) {
        layeredArchitecture()
                .consideringOnlyDependenciesInAnyPackage("com.projectj.projectj_java.app..")
                .layer("Domain").definedBy("..domain..")
                .layer("Application").definedBy("..application..")
                .layer("API").definedBy("..api..")
                .layer("Infrastructure").definedBy("..infrastructure..")

                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "API", "Infrastructure", "Domain")
                .whereLayer("Application").mayOnlyBeAccessedByLayers("API", "Infrastructure", "Application")
                .whereLayer("API").mayOnlyBeAccessedByLayers("Infrastructure", "Application") // For DTOs
                // Infrastructure implements domain ports, so it is accessed by
                // Application/Domain (via interfaces)
                // but at runtime, but ArchUnit checks static dependencies.
                // In Hexagonal, Application shouldn't depend on Infrastructure (classes).
                .check(importedClasses);
    }

}
