package io.github.avtaritt.lynx.core.secrets;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class MaskingTest {

    @Test
    void maskHidesAnyValueButKeepsNull() {
        assertThat(Masking.mask("secret")).isEqualTo("****");
        assertThat(Masking.mask(null)).isNull();
    }

    @Test
    void redactReplacesEveryOccurrenceOfASecret() {
        String text = "token=abcd1234; retry with abcd1234";
        assertThat(Masking.redact(text, Set.of("abcd1234"))).isEqualTo("token=****; retry with ****");
    }

    @Test
    void longerSecretsAreReplacedFirst() {
        String text = "key=abcd-efgh";
        assertThat(Masking.redact(text, List.of("abcd", "abcd-efgh"))).isEqualTo("key=****");
    }

    @Test
    void veryShortValuesAreNotRedactedToAvoidMaskingCommonWords() {
        assertThat(Masking.redact("yes it is on", Set.of("on"))).isEqualTo("yes it is on");
    }

    @Test
    void nullAndEmptyInputsAreSafe() {
        assertThat(Masking.redact(null, Set.of("abcd"))).isNull();
        assertThat(Masking.redact("text", Set.of())).isEqualTo("text");
        assertThat(Masking.redact("text", null)).isEqualTo("text");
    }
}
