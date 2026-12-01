package io.github.avtaritt.lynx.guard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class GuardScannerTest {

    @Test
    void scansTestSourcesAndFeaturesOnly(@TempDir Path root) throws IOException {
        write(root, "app/src/test/java/a/BookingTest.java",
                "class BookingTest { @Test void ok() { assertThat(total).isEqualTo(42); } }");
        write(root, "app/src/main/java/a/App.java",
                "class App { void run() { assertThat(total).isEqualTo(42); } }");
        write(root, "app/target/test-classes/Copied.java",
                "class Copied { @Test void ok() { } }");
        write(root, "app/src/test/resources/features/booking.feature",
                "Feature: Booking\n  Scenario: Create\n    Then the status is 200\n");

        Snapshot snapshot = new GuardScanner().scan(root);

        assertThat(snapshot.problems()).isEmpty();
        assertThat(snapshot.units()).extracting(TestUnit::key).containsExactly(
                "app/src/test/java/a/BookingTest.java :: BookingTest#ok()",
                "app/src/test/resources/features/booking.feature :: Booking / Create");
        assertThat(snapshot.checkCount()).isEqualTo(2);
        assertThat(snapshot.score()).isEqualTo(6);
    }

    @Test
    void readsTheLynxRepository() throws IOException {
        Snapshot snapshot = new GuardScanner().scan(Path.of(".."));

        System.out.println("lynx-guard scan of this repository:" + System.lineSeparator() + snapshot.summary());
        assertThat(snapshot.problems()).isEmpty();
        assertThat(snapshot.units()).anyMatch(unit -> unit.file().startsWith("lynx-examples/")
                && unit.file().endsWith(".feature"));
        assertThat(snapshot.units()).anyMatch(unit -> unit.kind() == TestUnit.Kind.JAVA_METHOD);
        assertThat(snapshot.checkCount()).isGreaterThan(20);
    }

    @Test
    void decidesWhichFilesAreTestSources() {
        assertThat(GuardScanner.isTestSource("src/test/java/a/ATest.java")).isTrue();
        assertThat(GuardScanner.isTestSource("lynx-api/src/test/java/a/ATest.java")).isTrue();
        assertThat(GuardScanner.isTestSource("lynx-api/src/main/java/a/ApiClient.java")).isFalse();
        assertThat(GuardScanner.isTestSource("lynx-examples/src/test/resources/features/a.feature")).isTrue();
    }

    private static void write(Path root, String relative, String content) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
