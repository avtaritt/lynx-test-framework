package io.github.avtaritt.lynx.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LynxConfigTest {

    private static LynxConfig.Source config(Map<String, String> env, Map<String, String> dotEnv,
                                            Map<String, String> systemProps) {
        Properties system = new Properties();
        system.putAll(systemProps);
        return new LynxConfig.Source(system, env, dotEnv, LynxConfigTest.class.getClassLoader());
    }

    private static LynxConfig.Source config(Map<String, String> env) {
        return config(env, Map.of(), Map.of());
    }

    private static LynxConfig.Source config() {
        return config(Map.of());
    }

    @Test
    void environmentDefaultsToLocal() {
        assertThat(config().getEnvironment()).isEqualTo("local");
    }

    @Test
    void environmentComesFromLynxEnvVariable() {
        assertThat(config(Map.of("LYNX_ENV", "staging")).getEnvironment()).isEqualTo("staging");
    }

    @Test
    void systemPropertyEnvironmentBeatsVariable() {
        assertThat(config(Map.of("LYNX_ENV", "staging"), Map.of(), Map.of("lynx.env", "ci")).getEnvironment())
                .isEqualTo("ci");
    }

    @Test
    void readsDefaultsFile() {
        assertThat(config().get("sample.greeting")).isEqualTo("hello");
    }

    @Test
    void environmentFileOverridesDefaults() {
        assertThat(config().get("sample.layered")).isEqualTo("from-defaults");
        assertThat(config(Map.of("LYNX_ENV", "staging")).get("sample.layered")).isEqualTo("from-staging");
    }

    @Test
    void dotEnvOverridesFiles() {
        assertThat(config(Map.of(), Map.of("LYNX_SAMPLE_GREETING", "from-dotenv"), Map.of()).get("sample.greeting"))
                .isEqualTo("from-dotenv");
    }

    @Test
    void environmentVariableOverridesDotEnv() {
        LynxConfig.Source config = config(Map.of("LYNX_SAMPLE_GREETING", "from-env"),
                Map.of("LYNX_SAMPLE_GREETING", "from-dotenv"), Map.of());
        assertThat(config.get("sample.greeting")).isEqualTo("from-env");
    }

    @Test
    void systemPropertyOverridesEnvironmentVariable() {
        LynxConfig.Source config = config(Map.of("LYNX_SAMPLE_GREETING", "from-env"), Map.of(),
                Map.of("sample.greeting", "from-system"));
        assertThat(config.get("sample.greeting")).isEqualTo("from-system");
    }

    @Test
    void blankValueCountsAsMissing() {
        assertThat(config().getOptional("sample.blank")).isEmpty();
        assertThat(config().getOrDefault("sample.blank", "fallback")).isEqualTo("fallback");
    }

    @Test
    void missingValueExplainsWhereToSetIt() {
        assertThatThrownBy(() -> config().get("sample.absent"))
                .isInstanceOf(LynxConfig.ConfigException.class)
                .hasMessageContaining("'sample.absent'")
                .hasMessageContaining("environment 'local'")
                .hasMessageContaining("LYNX_SAMPLE_ABSENT")
                .hasMessageContaining("-Dsample.absent");
    }

    @Test
    void getIntParsesNumbersAndFallsBack() {
        assertThat(config().getInt("sample.number", 0)).isEqualTo(42);
        assertThat(config().getInt("sample.absent", 7)).isEqualTo(7);
    }

    @Test
    void getIntRejectsText() {
        assertThatThrownBy(() -> config().getInt("sample.notNumber", 0))
                .isInstanceOf(LynxConfig.ConfigException.class)
                .hasMessage("Config value 'sample.notNumber' must be a whole number but was 'forty-two'.");
    }

    @Test
    void getBooleanParsesAndFallsBack() {
        assertThat(config().getBoolean("sample.flag", false)).isTrue();
        assertThat(config().getBoolean("sample.absent", true)).isTrue();
        assertThat(config().getBoolean("sample.greeting", true)).isFalse();
    }

    @Test
    void secretsComeFromEnvironmentOnlyAndAreRemembered() {
        LynxConfig.Source config = config(Map.of("LYNX_AI_APIKEY", "sk-test-1234"));

        assertThat(config.getSecret("ai.apiKey")).isEqualTo("sk-test-1234");
        assertThat(config.getSecretValues()).containsExactly("sk-test-1234");
        assertThatThrownBy(() -> config.getSecret("sample.secretInFile"))
                .isInstanceOf(LynxConfig.ConfigException.class)
                .hasMessageContaining("LYNX_SAMPLE_SECRETINFILE")
                .hasMessageContaining("never read from property files");
    }

    @Test
    void envKeyIsUpperCaseWithPrefix() {
        assertThat(LynxConfig.toEnvKey("booker.baseUrl")).isEqualTo("LYNX_BOOKER_BASEURL");
        assertThat(LynxConfig.toEnvKey("ui.timeout-ms")).isEqualTo("LYNX_UI_TIMEOUT_MS");
    }

    @Test
    void dotEnvParsingHandlesCommentsQuotesAndExport() {
        Map<String, String> values = LynxConfig.parseDotEnv(List.of(
                "# comment", "", "NO_EQUALS", "=no-name",
                "export LYNX_A=\"double quoted\"", "LYNX_B='single'", "LYNX_C=value # trailing", "LYNX_D=\"pass #1\""));

        assertThat(values).containsExactlyInAnyOrderEntriesOf(Map.of(
                "LYNX_A", "double quoted", "LYNX_B", "single", "LYNX_C", "value", "LYNX_D", "pass #1"));
    }

    @Test
    void dotEnvIsFoundInParentFolder(@TempDir Path root) throws IOException {
        Files.writeString(root.resolve(".env"), "LYNX_A=from-root\n");
        Path module = Files.createDirectories(root.resolve("lynx-core"));

        assertThat(LynxConfig.readDotEnv(module)).containsEntry("LYNX_A", "from-root");
    }
}
