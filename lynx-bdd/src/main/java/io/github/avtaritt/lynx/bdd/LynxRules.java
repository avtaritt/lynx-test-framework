package io.github.avtaritt.lynx.bdd;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import io.cucumber.java.en.Then;

import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

public final class LynxRules {

    public static final ArchRule STEP_DEFINITIONS_STAY_THIN = noClasses()
            .that().resideInAPackage("..stepdefinitions..")
            .should().dependOnClassesThat().resideInAnyPackage("org.openqa.selenium..", "io.restassured..")
            .because("step definitions only forward to step classes; browser and HTTP code belongs in steps");

    public static final ArchRule STEPS_DO_NOT_DEPEND_ON_CUCUMBER = noClasses()
            .that().resideInAPackage("..steps..")
            .should().dependOnClassesThat().resideInAPackage("io.cucumber..")
            .because("step classes hold the logic and must stay reusable without Cucumber");

    public static final ArchRule CHECK_STEPS_START_WITH_VERIFY = methods()
            .that().areAnnotatedWith(Then.class)
            .should().haveNameStartingWith("verify")
            .because("every check step is named verify... so it is easy to find and read");

    public static final ArchRule NO_HARD_WAITS = noClasses()
            .should().callMethod(Thread.class, "sleep", long.class)
            .because("tests wait for conditions with Lynx waits, never for a fixed time");

    private LynxRules() {
    }

    public static List<ArchRule> all() {
        return List.of(STEP_DEFINITIONS_STAY_THIN, STEPS_DO_NOT_DEPEND_ON_CUCUMBER,
                CHECK_STEPS_START_WITH_VERIFY, NO_HARD_WAITS);
    }

    public static void check(String... basePackages) {
        JavaClasses classes = new ClassFileImporter().importPackages(basePackages);
        if (classes.isEmpty()) {
            throw new IllegalStateException("No classes found in " + String.join(", ", basePackages)
                    + ". Check the package names.");
        }
        all().forEach(rule -> rule.allowEmptyShould(true).check(classes));
    }
}
