package io.github.binarybaggins.tavernkeeper.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String BASE_PACKAGE = "io.github.binarybaggins.tavernkeeper";

    private static final JavaClasses CLASSES = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages(BASE_PACKAGE);

    @Test
    void businessLogicShouldNotDependOnAdapters() {
        noClasses()
            .that()
            .resideInAPackage(BASE_PACKAGE + ".features..")
            .and()
            .resideOutsideOfPackages(BASE_PACKAGE + "..discord..", BASE_PACKAGE + "..persistence..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                BASE_PACKAGE + "..discord..",
                BASE_PACKAGE + ".features..persistence..",
                "net.dv8tion.jda..",
                "org.jdbi..",
                "org.sqlite..",
                "java.sql.."
            )
            .check(CLASSES);
    }

    @Test
    void persistenceShouldNotDependOnDiscord() {
        noClasses()
            .that()
            .resideInAPackage(BASE_PACKAGE + "..persistence..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(BASE_PACKAGE + "..discord..", "net.dv8tion.jda..")
            .check(CLASSES);
    }

    @Test
    void featureDiscordAdaptersShouldNotDependOnPersistenceImplementations() {
        noClasses()
            .that()
            .resideInAPackage(BASE_PACKAGE + ".features..discord..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(BASE_PACKAGE + ".features..persistence..", "org.jdbi..", "org.sqlite..", "java.sql..")
            .check(CLASSES);
    }
}
