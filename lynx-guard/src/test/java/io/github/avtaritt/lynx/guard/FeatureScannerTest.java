package io.github.avtaritt.lynx.guard;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureScannerTest {

    private static final String FEATURE = """
            @api
            Feature: Bookings

              Background:
                Given the booking service is up

              Scenario: Create a booking
                When I create a booking for "Sally"
                Then the response status is 200
                And the response has these values:
                  | firstname  | Sally |
                  | totalprice | 111   |
                And the response matches the schema "booking.json"

              @wip
              Scenario Outline: Search by name
                When I search for "<name>"
                Then the results contain "<name>"
                But the token is present

                Examples:
                  | name  |
                  | Sally |
            """;

    @Test
    void scenariosAndBackgroundBecomeUnits() {
        List<TestUnit> units = scan(FEATURE);

        assertThat(units).extracting(TestUnit::name).containsExactly("Bookings / Background",
                "Bookings / Create a booking", "Bookings / Search by name");
        assertThat(units).extracting(TestUnit::kind).containsExactly(TestUnit.Kind.BACKGROUND,
                TestUnit.Kind.SCENARIO, TestUnit.Kind.SCENARIO);
        assertThat(units.getFirst().checks()).isEmpty();
    }

    @Test
    void thenStepsAndTheirAndStepsAreChecks() {
        List<Check> checks = scan(FEATURE).get(1).checks();

        assertThat(checks).extracting(Check::target).containsExactly("the response status is {}",
                "the response has these values:", "the response matches the schema {}");
        assertThat(checks).extracting(Check::expected).containsExactly("200",
                "firstname | Sally ; totalprice | 111", "\"booking.json\"");
        assertThat(checks).extracting(Check::strength).containsExactly(Strength.EXACT, Strength.EXACT,
                Strength.PARTIAL);
    }

    @Test
    void outlineKeepsMarkersAndExamples() {
        TestUnit outline = scan(FEATURE).get(2);

        assertThat(outline.markers()).containsExactly("@wip");
        assertThat(outline.examples()).containsExactly("name", "Sally");
        assertThat(outline.checks()).extracting(Check::strength).containsExactly(Strength.PARTIAL,
                Strength.PRESENCE);
    }

    @Test
    void removingAThenStepLowersTheCount() {
        String after = FEATURE.replace("    And the response matches the schema \"booking.json\"\n", "");

        assertThat(scan(FEATURE).get(1).checks()).hasSize(3);
        assertThat(scan(after).get(1).checks()).hasSize(2);
    }

    @Test
    void changedValueKeepsTheTargetButNotTheExpected() {
        Check before = scan(FEATURE).get(1).checks().getFirst();
        Check after = scan(FEATURE.replace("status is 200", "status is 201")).get(1).checks().getFirst();

        assertThat(after.target()).isEqualTo(before.target());
        assertThat(after.expected()).isEqualTo("201");
    }

    @Test
    void docStringIsPartOfTheExpectedValue() {
        String feature = """
                Feature: Echo
                  Scenario: Body
                    When I send a ping
                    Then the body is:
                      \"\"\"
                      {"reply": "pong"}
                      \"\"\"
                """;

        assertThat(scan(feature).getFirst().checks()).singleElement()
                .extracting(Check::expected).isEqualTo("{\"reply\": \"pong\"}");
    }

    @Test
    void featureTagsReachEveryScenario() {
        String feature = """
                @wip
                Feature: Draft
                  Scenario: One
                    Then the page title is "Home"
                """;

        assertThat(scan(feature).getFirst().markers()).containsExactly("@wip");
    }

    @Test
    void duplicateScenarioNamesStayUnique() {
        String feature = """
                Feature: Twins
                  Scenario: Same
                    Then it works
                  Scenario: Same
                    Then it works
                """;

        assertThat(scan(feature)).extracting(TestUnit::name).containsExactly("Twins / Same", "Twins / Same (2)");
    }

    @Test
    void stepWordsDecideStrength() {
        assertThat(FeatureScanner.stepStrength("the error message is shown")).isEqualTo(Strength.PRESENCE);
        assertThat(FeatureScanner.stepStrength("the list contains \"Apple\"")).isEqualTo(Strength.PARTIAL);
        assertThat(FeatureScanner.stepStrength("the response time is below 2000")).isEqualTo(Strength.PARTIAL);
        assertThat(FeatureScanner.stepStrength("the total is \"42\"")).isEqualTo(Strength.EXACT);
    }

    private static List<TestUnit> scan(String text) {
        return new FeatureScanner().scan("features/bookings.feature", text);
    }
}
