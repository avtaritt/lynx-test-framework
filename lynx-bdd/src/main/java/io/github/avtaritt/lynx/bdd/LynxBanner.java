package io.github.avtaritt.lynx.bdd;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Result;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCase;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestRunFinished;
import io.cucumber.plugin.event.TestRunStarted;
import io.github.avtaritt.lynx.core.LynxConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class LynxBanner implements ConcurrentEventListener {

    private static final String LOGO = """

               ##         ##    ##   ##    ##   ##    ##
               ##          ##  ##    ###   ##    ##  ##
               ##           ####     ####  ##     ####
               ##            ##      ## ## ##      ##
               ##            ##      ##  ####     ####
               ##            ##      ##   ###    ##  ##
               ########      ##      ##    ##   ##    ##

            """;
    private static final String LINE = "   " + "=".repeat(60);

    private final Map<Status, AtomicInteger> results = new ConcurrentHashMap<>();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunStarted.class, event -> printStart());
        publisher.registerHandlerFor(TestCaseFinished.class, this::printScenario);
        publisher.registerHandlerFor(TestRunFinished.class, event -> printSummary());
    }

    private void printStart() {
        System.out.println(LOGO + LINE
                + "\n   environment : " + LynxConfig.getEnvironment()
                + "\n   threads     : " + LynxParallelism.threads()
                + "\n   tags        : " + System.getProperty("cucumber.filter.tags", "all")
                + "\n   browser     : " + LynxConfig.getOrDefault("ui.browser", "chrome")
                + (LynxConfig.getBoolean("ui.headless", false) ? " (headless)" : " (visible)")
                + "\n" + LINE);
    }

    private void printScenario(TestCaseFinished event) {
        Result result = event.getResult();
        results.computeIfAbsent(result.getStatus(), status -> new AtomicInteger()).incrementAndGet();
        TestCase scenario = event.getTestCase();
        String file = scenario.getUri().toString();
        StringBuilder line = new StringBuilder()
                .append("   ").append(label(result.getStatus())).append("  ")
                .append(scenario.getName())
                .append("  (").append(file.substring(file.lastIndexOf('/') + 1)).append(':')
                .append(scenario.getLocation().getLine()).append(", ")
                .append(result.getDuration().toMillis()).append(" ms)");
        if (result.getError() != null) {
            String message = String.valueOf(result.getError().getMessage()).strip();
            message.lines().limit(4).forEach(text -> line.append("\n           ").append(text.strip()));
        }
        System.out.println(line);
    }

    private void printSummary() {
        System.out.println(LINE
                + "\n   LYNX finished: " + count(Status.PASSED) + " passed, " + count(Status.FAILED) + " failed, "
                + (count(Status.SKIPPED) + count(Status.PENDING) + count(Status.UNDEFINED)) + " skipped or undefined"
                + "\n   Report: allure open allure-report"
                + "\n" + LINE);
    }

    private static String label(Status status) {
        return switch (status) {
            case PASSED -> "PASS";
            case FAILED -> "FAIL";
            default -> "SKIP";
        };
    }

    private int count(Status status) {
        AtomicInteger value = results.get(status);
        return value == null ? 0 : value.get();
    }
}
