package io.github.avtaritt.lynx.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class SelfHealingTest {

    private static final Fingerprint USERNAME = field("username", "username", "text", "Username");
    private static final Fingerprint PASSWORD = field("password", "password", "password", "Password");

    @Test
    void renamedIdStillMatchesWell() {
        Fingerprint renamed = field("user-name", "username", "text", "Username");

        assertThat(FingerprintMatcher.score(USERNAME, renamed)).isGreaterThan(0.9);
        assertThat(FingerprintMatcher.score(USERNAME, PASSWORD)).isLessThan(0.2);
    }

    @Test
    void identicalFingerprintScoresOne() {
        assertThat(FingerprintMatcher.score(USERNAME, USERNAME)).isCloseTo(1.0, within(0.0001));
    }

    @Test
    void differentTagNeverMatches() {
        Fingerprint button = new Fingerprint("", "button", "username", "username", "", "", "", "", "", "", "", "",
                "", "", "div", "");

        assertThat(FingerprintMatcher.score(USERNAME, button)).isZero();
    }

    @Test
    void similarityUsesLetterPairs() {
        assertThat(FingerprintMatcher.similarity("username", "user-name")).isCloseTo(0.8, within(0.001));
        assertThat(FingerprintMatcher.similarity("Login", "login")).isEqualTo(1.0);
        assertThat(FingerprintMatcher.similarity("username", "password")).isZero();
        assertThat(FingerprintMatcher.tokenOverlap("btn btn-primary", "btn btn-large")).isCloseTo(1.0 / 3, within(0.001));
    }

    @Test
    void suggestionsPreferStableAttributes() {
        Fingerprint link = new Fingerprint("", "a", "", "", "", "Sign in", "nav-link", "", "Sign in to the shop", "",
                "/login", "", "login-link", "", "li", "#menu > li:nth-of-type(2) > a:nth-of-type(1)");

        List<Locator> options = SelfHealing.suggestions("Shop.login", link);

        assertThat(options).extracting(locator -> HealEvent.describe(locator)).containsExactly(
                "css=[data-testid='login-link']",
                "css=a[aria-label='Sign in to the shop']",
                "xpath=//a[normalize-space()='Sign in']",
                "css=#menu > li:nth-of-type(2) > a:nth-of-type(1)");
        assertThat(options).extracting(Locator::name).containsOnly("Shop.login");
    }

    @Test
    void idComesFirstWhenPresent() {
        assertThat(SelfHealing.suggestions("Practice.username", field("user-name", "username", "text", "Username")))
                .first().extracting(locator -> HealEvent.describe(locator)).isEqualTo("id=user-name");
    }

    @Test
    void describedLocatorTurnsBackIntoALocator() {
        Locator locator = SelfHealing.toLocator("Shop.search", "partial-link-text=Search");

        assertThat(locator.type()).isEqualTo(Locator.Type.PARTIAL_LINK_TEXT);
        assertThat(locator.value()).isEqualTo("Search");
        assertThat(HealEvent.describe(Locator.css("A.b", "#x > y"))).isEqualTo("css=#x > y");
    }

    @Test
    void cssStringsAreQuotedSafely() {
        assertThat(SelfHealing.cssString("it's")).isEqualTo("'it\\'s'");
    }

    @Test
    void fingerprintsAreSavedPerPageAndMerged(@TempDir Path folder) throws Exception {
        FingerprintStore.write(folder, Map.of("Practice.username", USERNAME));
        int changed = FingerprintStore.write(folder, Map.of("Practice.password", PASSWORD, "Shop.search",
                field("search", "q", "search", "")));

        assertThat(changed).isEqualTo(2);
        assertThat(FingerprintStore.read(folder.resolve("Practice.json"))).containsOnlyKeys("Practice.password",
                "Practice.username");
        assertThat(FingerprintStore.read(folder.resolve("Shop.json")).get("Shop.search").name()).isEqualTo("q");
        assertThat(Files.readString(folder.resolve("Practice.json"))).contains("\"label\" : \"Username\"");
        assertThat(FingerprintStore.write(folder, Map.of("Practice.username", USERNAME))).isZero();
    }

    @Test
    void fingerprintFilesAreNamedAfterTheLocatorPrefix() {
        assertThat(FingerprintStore.prefix("Practice.username")).isEqualTo("Practice");
        assertThat(FingerprintStore.prefix("loose")).isEqualTo("Pages");
        assertThat(FingerprintStore.prefix("My Page.button")).isEqualTo("My_Page");
    }

    @Test
    void unreadableFileIsIgnored(@TempDir Path folder) throws Exception {
        Path file = folder.resolve("Broken.json");
        Files.writeString(file, "{ not json");

        assertThat(FingerprintStore.read(file)).isEmpty();
    }

    @Test
    void healingModeCanBeForcedForOneAction() {
        AtomicReference<HealingMode> inside = new AtomicReference<>();
        HealingMode before = HealingMode.current();

        HealingMode.runWith(HealingMode.OFF, () -> inside.set(HealingMode.current()));

        assertThat(inside.get()).isEqualTo(HealingMode.OFF);
        assertThat(HealingMode.current()).isEqualTo(before);
    }

    @Test
    void healEventReadsWell() {
        HealEvent event = new HealEvent("Practice.username", "id=username", "id=user-name", 0.93, 0.06,
                HealingMode.WARN, "http://localhost:7080/login");

        assertThat(event.describe()).isEqualTo("Practice.username: id=username no longer matches; healed to "
                + "id=user-name (score 0.93, next best 0.06) on http://localhost:7080/login");
        assertThat(new LocatorHealedException(event).getMessage()).contains("score 0.93", "id=user-name",
                "ui.healing.mode=warn");
    }

    private static Fingerprint field(String id, String name, String type, String label) {
        return new Fingerprint("", "input", id, name, type, "", "", "", "", "", "", "", "", label, "div", "");
    }
}
