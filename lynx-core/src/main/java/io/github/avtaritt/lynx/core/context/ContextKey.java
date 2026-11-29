package io.github.avtaritt.lynx.core.context;

import java.util.Objects;

/**
 * A typed key for {@link ScenarioContext}. Declare keys as constants so every step
 * class uses the same name and type:
 *
 * <pre>{@code
 * public static final ContextKey<Integer> BOOKING_ID = ContextKey.of("bookingId", Integer.class);
 * }</pre>
 *
 * @param name a readable name, shown in error messages
 * @param type the type of value stored under this key
 */
public record ContextKey<T>(String name, Class<T> type) {

    public ContextKey {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Context key name must not be blank");
        }
    }

    public static <T> ContextKey<T> of(String name, Class<T> type) {
        return new ContextKey<>(name, type);
    }
}
