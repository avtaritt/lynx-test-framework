package io.github.avtaritt.lynx.core.config;

import io.github.avtaritt.lynx.core.secrets.EnvSecretProvider;
import io.github.avtaritt.lynx.core.secrets.Secrets;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LynxConfigTest {

    private static LynxConfig config(Map<String, String> env, Map<String, String> systemProps) {
        Properties system = new Properties();
        system.putAll(systemProps);
        Secrets secrets = new Secrets(List.of(new EnvSecretProvider(env)));
        return new LynxConfig(system, secrets, LynxConfigTest.class.getClassLoader());
    }

    private static LynxConfig config() {
        return config(Map.of(), Map.of());
    }

    @Test
    void environmentDefaultsToLocal() {
        assertThat(config().environment()).isEqualTo("local");
    }

    @Test
    void environmentComesFromLynxEnvVariable() {
        assertThat(config(Map.of("LYNX_ENV", "staging"), Map.of()).environment()).isEqualTo("staging");
    }

    @Test
    void systemPropertyEnvironmentBeatsVariable() {
        LynxConfig config = config(Map.of("LYNX_ENV", "staging"), Map.of("lynx.env", "ci"));
        assertThat(config.environment()).isEqualTo("ci");
    }

    @Test
    void readsDefaultsFile() {
        assertThat(config().require("sample.greeting")).isEqualTo("hello");
    }

    @Test
    void environmentFileOverridesDefaults() {
        assertThat(config().require("sample.layered")).isEqualTo("from-defaults");
        assertThat(config(Map.of("LYNX_ENV", "staging"), Map.of()).require("sample.layered"))
                .isEqualTo("from-staging");
    }

    @Test
    void environmentVariableOverridesFiles() {
        LynxConfig config = config(Map.of("LYNX_SAMPLE_GREETING", "from-env"), Map.of());
        assertThat(config.require("sample.greeting")).isEqualTo("from-env");
    }

    @Test
    void systemPropertyOverridesEnvironmentVariable() {
        LynxConfig config = config(Map.of("LYNX_SAMPLE_GREETING", "from-env"),
                Map.of("sample.greeting", "from-system"));
        assertThat(config.require("sample.greeting")).isEqualTo("from-system");
    }

    @Test
    void blankValueCountsAsMissing() {
        assertThat(config().find("sample.blank")).isEmpty();
        assertThat(config().get("sample.blank", "fallback")).isEqualTo("fallback");
    }

    @Test
    void missingRequiredValueExplainsWhereToSetIt() {
        assertThatThrownBy(() -> config().require("sample.absent"))
                .isInstanceOf(LynxConfigException.class)
                .hasMessageContaining("'sample.absent'")
                .hasMessageContaining("environment 'local'")
                .hasMessageContaining("LYNX_SAMPLE_ABSENT")
                .hasMessageContaining("-Dsample.absent");
    }

    @Test
    void getIntParsesNumbersAndFallsBackWhenUnset() {
        assertThat(config().getInt("sample.number", 0)).isEqualTo(42);
        assertThat(config().getInt("sample.absent", 7)).isEqualTo(7);
    }

    @Test
    void getIntRejectsTextThatIsNotANumber() {
        assertThatThrownBy(() -> config().getInt("sample.notNumber", 0))
                .isInstanceOf(LynxConfigException.class)
                .hasMessage("Config value 'sample.notNumber' must be a whole number but was 'forty-two'.");
    }

    @Test
    void getBooleanParsesTrueAndFallsBackWhenUnset() {
        assertThat(config().getBoolean("sample.flag", false)).isTrue();
        assertThat(config().getBoolean("sample.absent", true)).isTrue();
        assertThat(config().getBoolean("sample.greeting", true)).isFalse();
    }

    @Test
    void secretsAreReadFromEnvironmentOnly() {
        LynxConfig config = config(Map.of("LYNX_AI_APIKEY", "sk-test-1234"), Map.of());
        assertThat(config.requireSecret("ai.apiKey")).isEqualTo("sk-test-1234");
        assertThat(config.findSecret("sample.secretInFile")).isEmpty();
    }

    @Test
    void missingSecretSaysWhereToProvideIt() {
        assertThatThrownBy(() -> config().requireSecret("ai.apiKey"))
                .isInstanceOf(LynxConfigException.class)
                .hasMessageContaining("LYNX_AI_APIKEY")
                .hasMessageContaining("never read from property files");
    }

    @Test
    void secretValuesAreRememberedForMasking() {
        LynxConfig config = config(Map.of("LYNX_AI_APIKEY", "sk-test-1234", "LYNX_SAMPLE_GREETING", "plain"),
                Map.of());
        config.requireSecret("ai.apiKey");
        config.require("sample.greeting");

        assertThat(config.secretValues()).containsExactly("sk-test-1234");
    }
}
