package io.github.avtaritt.lynx.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class MaskingTest {

    @Test
    void maskHidesValueButKeepsNull() {
        assertThat(Masking.mask("secret")).isEqualTo("****");
        assertThat(Masking.mask(null)).isNull();
    }

    @Test
    void maskSecretsReplacesEveryOccurrenceLongestFirst() {
        assertThat(Masking.maskSecrets("t=abcd1234; again abcd1234", Set.of("abcd1234")))
                .isEqualTo("t=****; again ****");
        assertThat(Masking.maskSecrets("key=abcd-efgh", List.of("abcd", "abcd-efgh"))).isEqualTo("key=****");
    }

    @Test
    void shortValuesAreNotMasked() {
        assertThat(Masking.maskSecrets("yes it is on", Set.of("on"))).isEqualTo("yes it is on");
    }

    @Test
    void credentialHeadersAreMaskedWhateverTheirCase() {
        assertThat(Masking.maskHeader("Authorization", "Bearer abc")).isEqualTo("****");
        assertThat(Masking.maskHeader("COOKIE", "token=abc")).isEqualTo("****");
        assertThat(Masking.maskHeader("Content-Type", "application/json")).isEqualTo("application/json");
    }

    @Test
    void sensitiveJsonFieldsAreMasked() {
        String body = "{\"username\":\"admin\",\"password\":\"password123\",\"token\": \"abc123\"}";

        assertThat(Masking.maskJsonFields(body))
                .isEqualTo("{\"username\":\"admin\",\"password\":\"****\",\"token\": \"****\"}");
        assertThat(Masking.maskJsonFields(null)).isEmpty();
    }
}
