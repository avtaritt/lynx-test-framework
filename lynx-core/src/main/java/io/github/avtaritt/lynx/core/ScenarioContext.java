package io.github.avtaritt.lynx.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ScenarioContext {

    public record Key<T>(String name, Class<T> type) {

        public Key {
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(type, "type");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Key name must not be blank");
            }
        }

        public static <T> Key<T> of(String name, Class<T> type) {
            return new Key<>(name, type);
        }
    }

    private record Cleanup(String description, Runnable action) {
    }

    private final Map<Key<?>, Object> values = new ConcurrentHashMap<>();
    private final Deque<Cleanup> cleanups = new ArrayDeque<>();

    public <T> void set(Key<T> key, T value) {
        Objects.requireNonNull(key, "key");
        if (value == null) {
            throw new IllegalArgumentException("Cannot store null for key '" + key.name()
                    + "'. Check the step that produced the value.");
        }
        if (!key.type().isInstance(value)) {
            throw new IllegalArgumentException("Key '" + key.name() + "' holds "
                    + key.type().getSimpleName() + " but got " + value.getClass().getSimpleName());
        }
        values.put(key, value);
    }

    public <T> T get(Key<T> key) {
        return getOptional(key).orElseThrow(() -> new IllegalStateException(
                "No value for '" + key.name() + "' in this scenario. Was it set by an earlier step?"));
    }

    public <T> Optional<T> getOptional(Key<T> key) {
        Objects.requireNonNull(key, "key");
        return Optional.ofNullable(values.get(key)).map(key.type()::cast);
    }

    public boolean has(Key<?> key) {
        return values.containsKey(Objects.requireNonNull(key, "key"));
    }

    public void remove(Key<?> key) {
        values.remove(Objects.requireNonNull(key, "key"));
    }

    public void clear() {
        values.clear();
    }

    public synchronized void addCleanup(String description, Runnable action) {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(action, "action");
        cleanups.push(new Cleanup(description, action));
    }

    public synchronized List<String> runCleanups() {
        List<String> problems = new ArrayList<>();
        while (!cleanups.isEmpty()) {
            Cleanup cleanup = cleanups.pop();
            try {
                cleanup.action().run();
            } catch (RuntimeException e) {
                problems.add(cleanup.description() + " failed: " + e.getMessage());
            }
        }
        return problems;
    }
}
