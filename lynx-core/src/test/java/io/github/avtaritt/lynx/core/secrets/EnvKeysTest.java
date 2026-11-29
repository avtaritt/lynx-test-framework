package io.github.avtaritt.lynx.core.secrets;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnvKeysTest {

    @Test
    void dottedKeyBecomesUpperCaseWithPrefix() {
        assertThat(EnvKeys.toEnvKey("booker.baseUrl")).isEqualTo("LYNX_BOOKER_BASEURL");
    }

    @Test
    void anyNonAlphanumericCharacterBecomesUnderscore() {
        assertThat(EnvKeys.toEnvKey("ui.timeout-ms")).isEqualTo("LYNX_UI_TIMEOUT_MS");
    }

    @Test
    void blankKeyIsRejected() {
        assertThatThrownBy(() -> EnvKeys.toEnvKey(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Config key must not be blank");
    }
}
