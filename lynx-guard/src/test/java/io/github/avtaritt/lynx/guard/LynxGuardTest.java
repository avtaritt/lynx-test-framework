package io.github.avtaritt.lynx.guard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class LynxGuardTest {

    private static final String TEST_FILE = "app/src/test/java/BookingTest.java";

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    @Test
    void failsWhenACheckIsLoosenedAndWritesReports(@TempDir Path root) throws IOException {
        Path base = checkout(root, "base", "assertThat(total).isEqualTo(42);");
        Path head = checkout(root, "head", "assertThat(total).isNotNull();");
        Path markdown = root.resolve("guard-report.md");
        Path json = root.resolve("guard-report.json");

        int exit = run("--base", base.toString(), "--head", head.toString(), "--markdown", markdown.toString(),
                "--json", json.toString());

        assertThat(exit).isEqualTo(1);
        assertThat(text(out)).startsWith("lynx-guard: failed").contains("check loosened");
        assertThat(Files.readString(markdown)).startsWith("## lynx-guard: failed")
                .contains("### Failed (1)", "`assertions-reviewed`", "BookingTest#creates()");
        assertThat(Files.readString(json)).contains("\"failed\": true", "\"reviewed\": false",
                "\"level\": \"FAIL\"", "\"baseScore\": 3", "\"headScore\": 1");
    }

    @Test
    void reviewLabelLetsTheRunPass(@TempDir Path root) throws IOException {
        Path base = checkout(root, "base", "assertThat(total).isEqualTo(42);");
        Path head = checkout(root, "head", "assertThat(total).isNotNull();");

        int exit = run("--base", base.toString(), "--head", head.toString(), "--reviewed");

        assertThat(exit).isZero();
        assertThat(text(out)).startsWith("lynx-guard: failures accepted by review");
    }

    @Test
    void passesWhenNothingWasWeakened(@TempDir Path root) throws IOException {
        Path base = checkout(root, "base", "assertThat(total).isNotNull();");
        Path head = checkout(root, "head", "assertThat(total).isEqualTo(42);");

        assertThat(run("--base", base.toString(), "--head", head.toString())).isZero();
        assertThat(text(out)).startsWith("lynx-guard: passed").contains("STRENGTHENED");
    }

    @Test
    void missingBaseShowsUsage() {
        assertThat(run("--head", ".")).isEqualTo(2);
        assertThat(text(err)).contains("Usage: java -jar lynx-guard.jar");
    }

    @Test
    void unknownOptionShowsUsage() {
        assertThat(run("--base", ".", "--strict")).isEqualTo(2);
        assertThat(text(err)).startsWith("unknown option --strict");
    }

    @Test
    void jsonValuesAreEscaped() {
        assertThat(GuardReports.quote("say \"hi\"\n\\")).isEqualTo("\"say \\\"hi\\\"\\n\\\\\"");
    }

    private int run(String... args) {
        return LynxGuard.run(args, new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private static String text(ByteArrayOutputStream stream) {
        return stream.toString(StandardCharsets.UTF_8);
    }

    private static Path checkout(Path root, String name, String body) throws IOException {
        Path file = root.resolve(name).resolve(TEST_FILE);
        Files.createDirectories(file.getParent());
        Files.writeString(file, """
                class BookingTest {
                    @Test
                    void creates() {
                %s
                    }
                }
                """.formatted(body));
        return root.resolve(name);
    }
}
