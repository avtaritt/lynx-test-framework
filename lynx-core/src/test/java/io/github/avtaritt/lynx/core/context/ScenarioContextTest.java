package io.github.avtaritt.lynx.core.context;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScenarioContextTest {

    private static final ContextKey<Integer> BOOKING_ID = ContextKey.of("bookingId", Integer.class);
    private static final ContextKey<String> TOKEN = ContextKey.of("token", String.class);

    private final ScenarioContext context = new ScenarioContext();

    @Test
    void storedValueIsReturnedWithItsType() {
        context.put(BOOKING_ID, 42);

        Integer id = context.require(BOOKING_ID);
        assertThat(id).isEqualTo(42);
        assertThat(context.get(BOOKING_ID)).contains(42);
    }

    @Test
    void laterPutReplacesEarlierValue() {
        context.put(TOKEN, "first");
        context.put(TOKEN, "second");

        assertThat(context.require(TOKEN)).isEqualTo("second");
    }

    @Test
    void requireOnMissingKeyNamesTheKey() {
        assertThatThrownBy(() -> context.require(BOOKING_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No value for 'bookingId' in this scenario. Was it set by an earlier step?");
    }

    @Test
    void nullValuesAreRejected() {
        assertThatThrownBy(() -> context.put(TOKEN, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot store null for context key 'token'");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void valueOfWrongTypeIsRejectedEvenThroughRawTypes() {
        ContextKey raw = BOOKING_ID;
        assertThatThrownBy(() -> context.put(raw, "not a number"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Context key 'bookingId' holds Integer but got String");
    }

    @Test
    void keysWithSameNameButDifferentTypeAreDistinct() {
        ContextKey<String> idAsText = ContextKey.of("bookingId", String.class);
        context.put(BOOKING_ID, 42);

        assertThat(context.contains(BOOKING_ID)).isTrue();
        assertThat(context.contains(idAsText)).isFalse();
    }

    @Test
    void removeAndClearForgetValues() {
        context.put(BOOKING_ID, 1);
        context.put(TOKEN, "t");

        context.remove(BOOKING_ID);
        assertThat(context.contains(BOOKING_ID)).isFalse();
        assertThat(context.contains(TOKEN)).isTrue();

        context.clear();
        assertThat(context.contains(TOKEN)).isFalse();
    }

    @Test
    void blankKeyNameIsRejected() {
        assertThatThrownBy(() -> ContextKey.of(" ", String.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Context key name must not be blank");
    }
}
