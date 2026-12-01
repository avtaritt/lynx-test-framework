package io.github.avtaritt.lynx.guard;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GuardDiffTest {

    @Test
    void identicalCodeHasNoFindings() {
        GuardResult result = compareJava("assertThat(total).isEqualTo(42);", "assertThat(total).isEqualTo(42);");

        assertThat(result.findings()).isEmpty();
        assertThat(result.failed()).isFalse();
    }

    @Test
    void loosenedCheckFails() {
        GuardResult result = compareJava("assertThat(total).isEqualTo(42);", "assertThat(total).isNotNull();");

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .startsWith("check loosened from exact value (isEqualTo) to presence (isNotNull)");
    }

    @Test
    void removedCheckFails() {
        GuardResult result = compareJava("""
                response.verifyStatus(200);
                response.verifyValue("firstname", "Sally");
                """, "response.verifyStatus(200);");

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .isEqualTo("check removed: verifyValue on \"firstname\" expecting \"Sally\"");
    }

    @Test
    void checkThatCanNoLongerFailFails() {
        GuardResult result = compareJava("assertThat(total).isEqualTo(42);", """
                try {
                    assertThat(total).isEqualTo(42);
                } catch (AssertionError ignored) {
                }
                """);

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .startsWith("check can no longer fail (failure is caught and ignored)");
    }

    @Test
    void changedExpectedValueOnlyWarns() {
        GuardResult result = compareJava("response.verifyStatus(200);", "response.verifyStatus(201);");

        assertThat(result.failed()).isFalse();
        assertThat(result.warnings()).singleElement().extracting(Finding::message).asString()
                .startsWith("expected value changed from 200 to 201");
    }

    @Test
    void addedAndStrengthenedChecksPass() {
        GuardResult result = compareJava("assertThat(name).isNotNull();", """
                assertThat(name).isEqualTo("Sally");
                assertThat(total).isEqualTo(42);
                """);

        assertThat(result.failed()).isFalse();
        assertThat(result.strengthened()).extracting(Finding::message).allSatisfy(message ->
                assertThat(message).containsAnyOf("check strengthened", "check added"));
        assertThat(result.strengthened()).hasSize(2);
    }

    @Test
    void removingOneOfTwoSimilarChecksIsOneFailure() {
        GuardResult result = compareJava("""
                response.verifyStatus(201);
                response.verifyStatus(200);
                response.verifyStatus(404);
                """, """
                response.verifyStatus(201);
                response.verifyStatus(404);
                """);

        assertThat(result.warnings()).isEmpty();
        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .isEqualTo("check removed: verifyStatus expecting 200");
    }

    @Test
    void disablingATestFails() {
        String before = """
                class BookingTest {
                    @Test
                    void creates() {
                        assertThat(total).isEqualTo(42);
                    }
                }
                """;
        GuardResult result = GuardDiff.compare(java(before), java(before.replace("@Test", "@Disabled\n    @Test")));

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .isEqualTo("test is now skipped with @Disabled");
    }

    @Test
    void removedTestFails() {
        GuardResult result = GuardDiff.compare(java(wrap("assertThat(total).isEqualTo(42);")),
                java("class BookingTest {\n}\n"));

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .startsWith("test removed together with its 1 check.");
    }

    @Test
    void scenarioThatLosesAThenStepFails() {
        String before = """
                Feature: Bookings
                  Scenario: Create
                    When I create a booking
                    Then the response status is 200
                    And the response matches the schema "booking.json"
                """;
        String after = before.replace("    And the response matches the schema \"booking.json\"\n", "");

        GuardResult result = GuardDiff.compare(feature(before), feature(after));

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .isEqualTo("Then step removed: Then the response matches the schema {} [\"booking.json\"]");
    }

    @Test
    void wipTagAddedToScenarioFails() {
        String before = """
                Feature: Bookings
                  Scenario: Create
                    Then the response status is 200
                """;

        GuardResult result = GuardDiff.compare(feature(before),
                feature(before.replace("  Scenario: Create", "  @wip\n  Scenario: Create")));

        assertThat(result.failures()).singleElement().extracting(Finding::message).asString()
                .isEqualTo("test is now skipped with @wip");
    }

    @Test
    void changedStepValueOnlyWarns() {
        String before = """
                Feature: Bookings
                  Scenario: Create
                    Then the response status is 200
                """;

        GuardResult result = GuardDiff.compare(feature(before), feature(before.replace("200", "201")));

        assertThat(result.failed()).isFalse();
        assertThat(result.warnings()).hasSize(1);
    }

    @Test
    void shrunkExamplesTableWarns() {
        String before = """
                Feature: Search
                  Scenario Outline: By name
                    Then the results contain "<name>"
                    Examples:
                      | name  |
                      | Sally |
                      | Jim   |
                """;

        GuardResult result = GuardDiff.compare(feature(before), feature(before.replace("      | Jim   |\n", "")));

        assertThat(result.failed()).isFalse();
        assertThat(result.warnings()).singleElement().extracting(Finding::message).asString()
                .isEqualTo("examples table shrank from 2 to 1 rows");
    }

    private static GuardResult compareJava(String before, String after) {
        return GuardDiff.compare(java(wrap(before)), java(wrap(after)));
    }

    private static String wrap(String body) {
        return """
                class BookingTest {
                    @Test
                    void creates() {
                %s
                    }
                }
                """.formatted(body);
    }

    private static Snapshot java(String source) {
        List<String> problems = new ArrayList<>();
        List<TestUnit> units = new JavaScanner().scan("src/test/java/BookingTest.java", source, problems);
        assertThat(problems).isEmpty();
        return new Snapshot(units, problems);
    }

    private static Snapshot feature(String text) {
        return new Snapshot(new FeatureScanner().scan("features/bookings.feature", text), List.of());
    }
}
