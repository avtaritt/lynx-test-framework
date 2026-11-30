package io.github.avtaritt.lynx.core;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestDataTest {

    @Test
    void randomValuesHaveTheRequestedShape() {
        assertThat(TestData.randomText(8)).hasSize(8).matches("[a-z]+");
        assertThat(TestData.randomNumber(5, 5)).isEqualTo(5);
        assertThat(TestData.randomEmail()).startsWith("lynx-").endsWith("@example.com");
        assertThat(TestData.uniqueId()).isNotEqualTo(TestData.uniqueId());
    }

    @Test
    void datesAreRelativeToToday() {
        assertThat(TestData.daysFromToday(3, "yyyy-MM-dd")).isEqualTo(LocalDate.now().plusDays(3).toString());
        assertThat(TestData.today("yyyy-MM-dd")).isEqualTo(LocalDate.now().toString());
    }

    @Test
    void filesAreReadFromTheClasspath() {
        assertThat(TestData.readFile("lynx.properties")).contains("sample.");
        assertThat(TestData.readJson("sample.json", Map.class)).containsEntry("name", "Lynx");
    }

    @Test
    void oneEntryOfAJsonFileCanBeRead() {
        assertThat(TestData.readJsonEntry("sample.json", "guests", Map.class)).containsEntry("first", "Asha");
        assertThatThrownBy(() -> TestData.readJsonEntry("sample.json", "missing", Map.class))
                .hasMessage("No entry 'missing' in sample.json");
    }

    @Test
    void missingFileHasAClearMessage() {
        assertThatThrownBy(() -> TestData.readFile("nope.txt"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No file 'nope.txt' on the classpath");
    }

    @Test
    void tempFileHoldsTheContent() throws Exception {
        assertThat(Files.readString(TestData.createTempFile("a.txt", "hello"))).isEqualTo("hello");
    }
}
