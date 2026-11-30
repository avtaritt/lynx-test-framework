package io.github.avtaritt.lynx.bdd;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.avtaritt.lynx.ui.BasePage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

class ModuleRulesTest {

    private static JavaClasses lynx;

    @BeforeAll
    static void importLynx() {
        lynx = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("io.github.avtaritt.lynx");
        assertThat(lynx).as("Lynx classes found on the classpath").isNotEmpty();
    }

    @Test
    void coreDependsOnNoOtherLynxModuleOrTool() {
        noClasses().that().resideInAPackage("..lynx.core..")
                .should().dependOnClassesThat().resideInAnyPackage("..lynx.api..", "..lynx.ui..", "..lynx.bdd..",
                        "org.openqa.selenium..", "io.restassured..", "io.cucumber..")
                .check(lynx);
    }

    @Test
    void apiKnowsNothingAboutBrowsersOrCucumber() {
        noClasses().that().resideInAPackage("..lynx.api..")
                .should().dependOnClassesThat().resideInAnyPackage("..lynx.ui..", "..lynx.bdd..",
                        "org.openqa.selenium..", "io.cucumber..")
                .check(lynx);
    }

    @Test
    void uiKnowsNothingAboutHttpOrCucumber() {
        noClasses().that().resideInAPackage("..lynx.ui..")
                .should().dependOnClassesThat().resideInAnyPackage("..lynx.api..", "..lynx.bdd..",
                        "io.restassured..", "io.cucumber..")
                .check(lynx);
    }

    @Test
    void onlyBasePagePausesForAFixedTime() {
        noClasses().that().doNotHaveFullyQualifiedName(BasePage.class.getName())
                .should().callMethod(Thread.class, "sleep", long.class)
                .check(lynx);
    }
}
