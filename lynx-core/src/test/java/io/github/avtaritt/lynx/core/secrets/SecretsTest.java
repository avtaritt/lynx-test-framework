package io.github.avtaritt.lynx.core.secrets;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SecretsTest {

    @Test
    void firstProviderWithAValueWins() {
        Secrets secrets = new Secrets(List.of(
                new EnvSecretProvider(Map.of("LYNX_A", "first")),
                new EnvSecretProvider(Map.of("LYNX_A", "second"))));
        assertThat(secrets.find("a")).contains("first");
    }

    @Test
    void blankValuesAreSkippedSoTheNextProviderIsAsked() {
        Secrets secrets = new Secrets(List.of(
                new EnvSecretProvider(Map.of("LYNX_A", "  ")),
                new EnvSecretProvider(Map.of("LYNX_A", "second"))));
        assertThat(secrets.find("a")).contains("second");
    }

    @Test
    void valuesAreTrimmed() {
        Secrets secrets = new Secrets(List.of(new EnvSecretProvider(Map.of("LYNX_A", "  padded  "))));
        assertThat(secrets.find("a")).contains("padded");
    }

    @Test
    void onlyValuesReadAsSecretsAreRemembered() {
        Secrets secrets = new Secrets(List.of(new EnvSecretProvider(Map.of("LYNX_A", "plain", "LYNX_B", "hidden"))));
        secrets.find("a");
        secrets.findSecret("b");
        secrets.findSecret("missing");

        assertThat(secrets.resolvedSecretValues()).containsExactly("hidden");
    }
}
