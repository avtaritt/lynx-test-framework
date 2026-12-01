package io.github.avtaritt.lynx.guard;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JavaScannerTest {

    @Test
    void exactCheckLoosenedToPresenceScoresLower() {
        List<Check> before = checks("assertThat(total).isEqualTo(42);");
        List<Check> after = checks("assertThat(total).isNotNull();");

        assertThat(before).singleElement().satisfies(check -> {
            assertThat(check.strength()).isEqualTo(Strength.EXACT);
            assertThat(check.target()).isEqualTo("total");
            assertThat(check.expected()).isEqualTo("42");
        });
        assertThat(after).singleElement().extracting(Check::strength).isEqualTo(Strength.PRESENCE);
        assertThat(after.getFirst().strength().weakerThan(before.getFirst().strength())).isTrue();
    }

    @Test
    void lynxChecksAreScoredFromTheirNames() {
        List<Check> checks = checks("""
                response.verifyStatus(201).verifyValue("bookingid", 7).verifyMatchesSchema("schemas/booking.json");
                response.verifyBodyEquals(expected);
                response.verifyStatusIsSuccess();
                response.verifyValuePresent("token");
                page.verifyTextContains(HEADER, "Welcome");
                """);

        assertThat(checks).extracting(Check::method).containsExactly("verifyStatus", "verifyValue",
                "verifyMatchesSchema", "verifyBodyEquals", "verifyStatusIsSuccess", "verifyValuePresent",
                "verifyTextContains");
        assertThat(checks).extracting(Check::strength).containsExactly(Strength.EXACT, Strength.EXACT,
                Strength.PARTIAL, Strength.WHOLE, Strength.PRESENCE, Strength.PRESENCE, Strength.PARTIAL);
        assertThat(checks.get(1).target()).isEqualTo("\"bookingid\"");
        assertThat(checks.get(1).expected()).isEqualTo("7");
    }

    @Test
    void wholeObjectCheckLoosenedToSchemaCheck() {
        Check before = checks("assertThat(booking).usingRecursiveComparison().isEqualTo(expected);").getFirst();
        Check after = checks("response.verifyMatchesSchema(\"schemas/booking.json\");").getFirst();

        assertThat(before.strength()).isEqualTo(Strength.WHOLE);
        assertThat(after.strength()).isEqualTo(Strength.PARTIAL);
    }

    @Test
    void chainedChecksKeepSourceOrder() {
        assertThat(checks("assertThat(name).isNotNull().startsWith(\"Sal\").isEqualTo(\"Sally\");"))
                .extracting(Check::strength)
                .containsExactly(Strength.PRESENCE, Strength.PARTIAL, Strength.EXACT);
    }

    @Test
    void junitChecksReadExpectedThenActual() {
        Check check = checks("assertEquals(200, status);").getFirst();

        assertThat(check.strength()).isEqualTo(Strength.EXACT);
        assertThat(check.target()).isEqualTo("status");
        assertThat(check.expected()).isEqualTo("200");
    }

    @Test
    void hamcrestMatchersAreScored() {
        assertThat(checks("""
                assertThat(code, is(equalTo(200)));
                assertThat(body, containsString("ok"));
                assertThat(token, notNullValue());
                """)).extracting(Check::strength)
                .containsExactly(Strength.EXACT, Strength.PARTIAL, Strength.PRESENCE);
    }

    @Test
    void selfComparisonCannotFail() {
        List<Check> checks = checks("""
                assertThat(name).isEqualTo(name);
                assertEquals(status, status);
                """);

        assertThat(checks).extracting(Check::strength).containsOnly(Strength.CANNOT_FAIL);
        assertThat(checks).extracting(Check::note).containsOnly("compares a value with itself");
    }

    @Test
    void literalChecksCannotFail() {
        assertThat(checks("""
                assertTrue(true);
                assertThat(true).isTrue();
                assertThat(new Object()).isNotNull();
                assertNotNull("token");
                """)).extracting(Check::strength).containsOnly(Strength.CANNOT_FAIL);
    }

    @Test
    void checkWrappedInSwallowingCatchCannotFail() {
        String before = "assertThat(total).isEqualTo(42);";
        String after = """
                try {
                    assertThat(total).isEqualTo(42);
                } catch (AssertionError ignored) {
                }
                """;

        assertThat(checks(before).getFirst().strength()).isEqualTo(Strength.EXACT);
        assertThat(checks(after).getFirst().strength()).isEqualTo(Strength.CANNOT_FAIL);
        assertThat(checks(after).getFirst().note()).isEqualTo("failure is caught and ignored");
    }

    @Test
    void catchThatRethrowsOrCatchesOtherErrorsKeepsTheCheck() {
        assertThat(checks("""
                try {
                    assertThat(total).isEqualTo(42);
                } catch (AssertionError e) {
                    throw e;
                }
                try {
                    assertThat(count).isEqualTo(3);
                } catch (IOException e) {
                }
                """)).extracting(Check::strength).containsOnly(Strength.EXACT);
    }

    @Test
    void checkMovedUnderConditionCannotFail() {
        Check check = checks("""
                if (total != null) {
                    assertThat(total).isEqualTo(42);
                }
                """).getFirst();

        assertThat(check.strength()).isEqualTo(Strength.CANNOT_FAIL);
        assertThat(check.note()).isEqualTo("runs only when a condition holds");
    }

    @Test
    void callsThatAreNotChecksAreIgnored() {
        assertThat(checks("""
                list.contains(item);
                verify(mock).save(item);
                context.verifySoftChecks();
                assertThat(item);
                name.startsWith("S");
                """)).isEmpty();
    }

    @Test
    void disabledMarkersAreRead() {
        String source = """
                @Ignore
                class LegacyTest {
                    @Disabled("flaky")
                    @Test
                    void skipped() {
                        assertThat(total).isEqualTo(42);
                    }
                }
                """;

        TestUnit unit = scan(source).getFirst();

        assertThat(unit.markers()).containsExactly("@Disabled", "@Ignore");
        assertThat(unit.disabled()).isTrue();
    }

    @Test
    void unitsAreTestsOrMethodsWithChecks() {
        String source = """
                class BookingSteps {
                    void createBooking() {
                        client.post("/booking", body);
                    }

                    void verifyCreated(int id) {
                        response.verifyStatus(200);
                    }

                    @Test
                    void emptyTest() {
                    }

                    class Nested {
                        void verifyInner() {
                            assertThat(value).isEqualTo(1);
                        }
                    }
                }
                """;

        assertThat(scan(source)).extracting(TestUnit::name).containsExactly("BookingSteps#verifyCreated(int)",
                "BookingSteps#emptyTest()", "BookingSteps.Nested#verifyInner()");
    }

    @Test
    void unparsableSourceIsReportedNotThrown() {
        List<String> problems = new ArrayList<>();

        assertThat(new JavaScanner().scan("Broken.java", "class Broken { void x( }", problems)).isEmpty();
        assertThat(problems).singleElement().asString().startsWith("Broken.java: ");
    }

    private static List<Check> checks(String body) {
        String source = """
                class SampleTest {
                    @Test
                    void sample() {
                %s
                    }
                }
                """.formatted(body);
        return scan(source).getFirst().checks();
    }

    private static List<TestUnit> scan(String source) {
        List<String> problems = new ArrayList<>();
        List<TestUnit> units = new JavaScanner().scan("SampleTest.java", source, problems);
        assertThat(problems).isEmpty();
        return units;
    }
}
