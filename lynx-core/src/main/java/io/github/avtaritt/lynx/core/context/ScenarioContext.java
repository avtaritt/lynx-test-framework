package io.github.avtaritt.lynx.core.context;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared state for one scenario, such as the booking a Given step created for a Then
 * step to check. Cucumber's dependency injection creates a fresh instance for every
 * scenario, so nothing leaks between scenarios and they can run in parallel.
 *
 * <p>Values are stored under typed {@link ContextKey}s, so reading a value never needs a cast.
 */
public class ScenarioContext {

    private final Map<ContextKey<?>, Object> values = new ConcurrentHashMap<>();

    /** Stores a value, replacing any previous value for the key. Null values are rejected. */
    public <T> void put(ContextKey<T> key, T value) {
        Objects.requireNonNull(key, "key");
        if (value == null) {
            throw new IllegalArgumentException("Cannot store null for context key '" + key.name()
                    + "'. Remove the key instead, or check the step that produced the value.");
        }
        if (!key.type().isInstance(value)) {
            throw new IllegalArgumentException("Context key '" + key.name() + "' holds "
                    + key.type().getSimpleName() + " but got " + value.getClass().getSimpleName());
        }
        values.put(key, value);
    }

    /** The value for the key, if a previous step stored one. */
    public <T> Optional<T> get(ContextKey<T> key) {
        Objects.requireNonNull(key, "key");
        return Optional.ofNullable(values.get(key)).map(key.type()::cast);
    }

    /** The value for the key, or a clear error naming the missing key. */
    public <T> T require(ContextKey<T> key) {
        return get(key).orElseThrow(() -> new IllegalStateException(
                "No value for '" + key.name() + "' in this scenario. Was it set by an earlier step?"));
    }

    public boolean contains(ContextKey<?> key) {
        return values.containsKey(Objects.requireNonNull(key, "key"));
    }

    public void remove(ContextKey<?> key) {
        values.remove(Objects.requireNonNull(key, "key"));
    }

    public void clear() {
        values.clear();
    }
}
