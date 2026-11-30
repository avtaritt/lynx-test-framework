package io.github.avtaritt.lynx.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScenarioContextTest {

    private static final ScenarioContext.Key<Integer> BOOKING_ID = ScenarioContext.Key.of("bookingId", Integer.class);
    private static final ScenarioContext.Key<String> TOKEN = ScenarioContext.Key.of("token", String.class);

    private final ScenarioContext context = new ScenarioContext();

    @Test
    void storedValueComesBackWithItsType() {
        context.set(BOOKING_ID, 42);

        Integer id = context.get(BOOKING_ID);
        assertThat(id).isEqualTo(42);
        assertThat(context.getOptional(BOOKING_ID)).contains(42);
    }

    @Test
    void missingKeyGivesHelpfulMessage() {
        assertThatThrownBy(() -> context.get(BOOKING_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No value for 'bookingId' in this scenario. Was it set by an earlier step?");
    }

    @Test
    void nullIsRejected() {
        assertThatThrownBy(() -> context.set(TOKEN, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot store null for key 'token'");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void wrongTypeIsRejected() {
        ScenarioContext.Key raw = BOOKING_ID;
        assertThatThrownBy(() -> context.set(raw, "text"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Key 'bookingId' holds Integer but got String");
    }

    @Test
    void removeAndClearForgetValues() {
        context.set(BOOKING_ID, 1);
        context.set(TOKEN, "t");

        context.remove(BOOKING_ID);
        assertThat(context.has(BOOKING_ID)).isFalse();
        assertThat(context.has(TOKEN)).isTrue();

        context.clear();
        assertThat(context.has(TOKEN)).isFalse();
    }
}
