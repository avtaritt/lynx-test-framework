package io.github.avtaritt.lynx.ui;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class SelfHealing {

    private static final String FINGERPRINT_FUNCTION = """
            const fp = (e) => {
              const text = (value) => (value || '').trim().replace(/\\s+/g, ' ');
              const attr = (name) => e.getAttribute(name) || '';
              const path = (node) => {
                const parts = [];
                while (node && node.nodeType === 1) {
                  if (node.id) { parts.unshift('#' + CSS.escape(node.id)); break; }
                  let index = 1, sibling = node;
                  while ((sibling = sibling.previousElementSibling)) { if (sibling.tagName === node.tagName) index++; }
                  parts.unshift(node.tagName.toLowerCase() + ':nth-of-type(' + index + ')');
                  node = node.parentElement;
                }
                return parts.join(' > ');
              };
              return {
                tag: e.tagName.toLowerCase(), id: e.id || '', name: attr('name'), type: attr('type'),
                text: text(e.innerText || e.textContent).slice(0, 100), classes: attr('class'),
                placeholder: attr('placeholder'), ariaLabel: attr('aria-label'), title: attr('title'),
                href: attr('href'), role: attr('role'), testId: attr('data-testid') || attr('data-test'),
                label: e.labels && e.labels.length ? text(e.labels[0].innerText) : '',
                parent: e.parentElement ? e.parentElement.tagName.toLowerCase() : '', path: path(e)
              };
            };
            """;
    private static final String FINGERPRINT_SCRIPT = FINGERPRINT_FUNCTION + "return fp(arguments[0]);";
    private static final String CANDIDATES_SCRIPT = FINGERPRINT_FUNCTION + """
            return Array.from(document.getElementsByTagName(arguments[0]))
              .filter(e => e.getClientRects().length > 0)
              .slice(0, 500)
              .map(e => Object.assign(fp(e), {element: e}));
            """;
    private static final Set<String> TEXT_TAGS = Set.of("a", "button", "label", "span", "li", "td", "th", "h1",
            "h2", "h3", "h4", "p", "div", "option");

    private static final ThreadLocal<List<HealEvent>> SCENARIO = ThreadLocal.withInitial(ArrayList::new);
    private static final Queue<HealEvent> ALL = new ConcurrentLinkedQueue<>();

    record Candidate(WebElement element, Fingerprint fingerprint, double score) {
    }

    record Search(Optional<Candidate> match, double runnerUp, String reason) {
    }

    private SelfHealing() {
    }

    public static List<HealEvent> scenarioEvents() {
        return List.copyOf(SCENARIO.get());
    }

    public static List<HealEvent> endScenario() {
        List<HealEvent> events = List.copyOf(SCENARIO.get());
        SCENARIO.remove();
        return events;
    }

    public static List<HealEvent> allEvents() {
        return List.copyOf(ALL);
    }

    static void capture(WebDriver driver, Locator locator, WebElement element) {
        if (FingerprintStore.seen(locator.name())) {
            return;
        }
        try {
            Object values = ((JavascriptExecutor) driver).executeScript(FINGERPRINT_SCRIPT, element);
            if (values instanceof Map<?, ?> map) {
                FingerprintStore.remember(locator.name(), Fingerprint.from(HealEvent.describe(locator), map));
            }
        } catch (RuntimeException ignored) {
        }
    }

    static Optional<HealEvent> known(Locator locator) {
        List<HealEvent> events = SCENARIO.get();
        for (int i = events.size() - 1; i >= 0; i--) {
            if (events.get(i).locatorName().equals(locator.name())) {
                return Optional.of(events.get(i));
            }
        }
        return Optional.empty();
    }

    static Search search(WebDriver driver, Locator broken) {
        Optional<Fingerprint> stored = FingerprintStore.find(broken.name());
        if (stored.isEmpty()) {
            return new Search(Optional.empty(), 0, "no fingerprint is stored for " + broken.name()
                    + ", so there is nothing to compare with. Run the scenario once locally while it still passes.");
        }
        List<Candidate> candidates = new ArrayList<>();
        Object raw = ((JavascriptExecutor) driver).executeScript(CANDIDATES_SCRIPT, stored.get().tag());
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map && map.get("element") instanceof WebElement element) {
                    Fingerprint found = Fingerprint.from("", map);
                    candidates.add(new Candidate(element, found, FingerprintMatcher.score(stored.get(), found)));
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(Candidate::score).reversed());
        if (candidates.isEmpty()) {
            return new Search(Optional.empty(), 0, "no visible <" + stored.get().tag() + "> element is on the page");
        }
        Candidate best = candidates.getFirst();
        double runnerUp = candidates.size() > 1 ? candidates.get(1).score() : 0;
        if (best.score() < FingerprintMatcher.THRESHOLD) {
            return new Search(Optional.empty(), runnerUp, String.format(Locale.ROOT,
                    "the best match scored %.2f, below the %.2f needed", best.score(), FingerprintMatcher.THRESHOLD));
        }
        if (best.score() - runnerUp < FingerprintMatcher.MARGIN) {
            return new Search(Optional.empty(), runnerUp, String.format(Locale.ROOT,
                    "two elements match almost equally (%.2f and %.2f), so Lynx will not guess", best.score(), runnerUp));
        }
        return new Search(Optional.of(best), runnerUp, "");
    }

    static HealEvent record(WebDriver driver, Locator broken, Candidate match, double runnerUp, HealingMode mode) {
        Locator suggested = suggest(driver, broken, match);
        HealEvent event = new HealEvent(broken.name(), HealEvent.describe(broken), HealEvent.describe(suggested),
                match.score(), runnerUp, mode, currentPage(driver));
        report(event);
        return event;
    }

    static void report(HealEvent event) {
        boolean already = SCENARIO.get().stream().anyMatch(earlier -> earlier.locatorName().equals(event.locatorName())
                && earlier.suggested().equals(event.suggested()));
        if (already) {
            return;
        }
        SCENARIO.get().add(event);
        ALL.add(event);
        if (event.mode() == HealingMode.WARN) {
            System.err.println("   HEALED " + event.describe());
        }
    }

    static Locator toLocator(String name, String described) {
        int split = described.indexOf('=');
        String kind = described.substring(0, split).toUpperCase(Locale.ROOT).replace('-', '_');
        return new Locator(name, Locator.Type.valueOf(kind), described.substring(split + 1));
    }

    static List<Locator> suggestions(String name, Fingerprint found) {
        List<Locator> options = new ArrayList<>();
        String tag = found.tag();
        if (!found.id().isEmpty()) {
            options.add(Locator.id(name, found.id()));
        }
        if (!found.testId().isEmpty()) {
            options.add(Locator.css(name, "[data-testid=" + cssString(found.testId()) + "]"));
        }
        if (!found.name().isEmpty()) {
            options.add(Locator.css(name, tag + "[name=" + cssString(found.name()) + "]"));
        }
        if (!found.ariaLabel().isEmpty()) {
            options.add(Locator.css(name, tag + "[aria-label=" + cssString(found.ariaLabel()) + "]"));
        }
        if (!found.placeholder().isEmpty()) {
            options.add(Locator.css(name, tag + "[placeholder=" + cssString(found.placeholder()) + "]"));
        }
        if (!found.text().isEmpty() && found.text().length() <= 60 && TEXT_TAGS.contains(tag)) {
            options.add(Locator.xpath(name, "//" + tag + "[normalize-space()=" + Locator.xpathLiteral(found.text()) + "]"));
        }
        if (!found.path().isEmpty()) {
            options.add(Locator.css(name, found.path()));
        }
        return options;
    }

    static String cssString(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    private static Locator suggest(WebDriver driver, Locator broken, Candidate match) {
        List<Locator> options = suggestions(broken.name(), match.fingerprint());
        for (Locator option : options) {
            try {
                List<WebElement> found = driver.findElements(option.by());
                if (found.size() == 1 && found.getFirst().equals(match.element())) {
                    return option;
                }
            } catch (RuntimeException invalidSelector) {
            }
        }
        return options.isEmpty() ? broken : options.getLast();
    }

    private static String currentPage(WebDriver driver) {
        try {
            return driver.getCurrentUrl();
        } catch (RuntimeException e) {
            return "an unknown page";
        }
    }
}
