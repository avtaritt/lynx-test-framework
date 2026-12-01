package io.github.avtaritt.lynx.ui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.github.avtaritt.lynx.core.LynxConfig;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FingerprintStore {

    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    private static final TypeReference<TreeMap<String, Fingerprint>> FILE_TYPE = new TypeReference<>() {
    };

    private static final Map<String, Fingerprint> SEEN = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, Fingerprint>> LOADED = new ConcurrentHashMap<>();
    private static final AtomicBoolean HOOK = new AtomicBoolean();

    private FingerprintStore() {
    }

    public static boolean recording() {
        return !HealingMode.onCi() && HealingMode.configured() != HealingMode.OFF
                && LynxConfig.getBoolean("ui.healing.record", true);
    }

    public static Path directory() {
        return Path.of(LynxConfig.getOrDefault("ui.healing.fingerprintDir", "src/test/resources/lynx-fingerprints"));
    }

    static boolean seen(String locatorName) {
        return SEEN.containsKey(locatorName);
    }

    static void remember(String locatorName, Fingerprint fingerprint) {
        SEEN.put(locatorName, fingerprint);
        if (recording() && HOOK.compareAndSet(false, true)) {
            Runtime.getRuntime().addShutdownHook(new Thread(FingerprintStore::save, "lynx-fingerprints"));
        }
    }

    static Optional<Fingerprint> find(String locatorName) {
        Fingerprint fresh = SEEN.get(locatorName);
        if (fresh != null) {
            return Optional.of(fresh);
        }
        return Optional.ofNullable(LOADED.computeIfAbsent(prefix(locatorName), FingerprintStore::load).get(locatorName));
    }

    public static synchronized int save() {
        if (!recording() || SEEN.isEmpty()) {
            return 0;
        }
        try {
            return write(directory(), Map.copyOf(SEEN));
        } catch (UncheckedIOException e) {
            System.err.println("Lynx could not save locator fingerprints: " + e.getMessage());
            return 0;
        }
    }

    static int write(Path directory, Map<String, Fingerprint> fingerprints) {
        Map<String, Map<String, Fingerprint>> byPrefix = new TreeMap<>();
        fingerprints.forEach((name, fingerprint) ->
                byPrefix.computeIfAbsent(prefix(name), key -> new TreeMap<>()).put(name, fingerprint));
        int written = 0;
        try {
            Files.createDirectories(directory);
            for (Map.Entry<String, Map<String, Fingerprint>> entry : byPrefix.entrySet()) {
                Path file = directory.resolve(entry.getKey() + ".json");
                TreeMap<String, Fingerprint> merged = read(file);
                merged.putAll(entry.getValue());
                String text = JSON.writeValueAsString(merged) + System.lineSeparator();
                if (!Files.exists(file) || !Files.readString(file, StandardCharsets.UTF_8).equals(text)) {
                    Files.writeString(file, text, StandardCharsets.UTF_8);
                    written++;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return written;
    }

    static TreeMap<String, Fingerprint> read(Path file) {
        if (!Files.exists(file)) {
            return new TreeMap<>();
        }
        try {
            return JSON.readValue(file.toFile(), FILE_TYPE);
        } catch (IOException e) {
            System.err.println("Lynx ignored an unreadable fingerprint file " + file + ": " + e.getMessage());
            return new TreeMap<>();
        }
    }

    static String prefix(String locatorName) {
        int dot = locatorName.indexOf('.');
        String prefix = dot > 0 ? locatorName.substring(0, dot) : "Pages";
        String safe = prefix.replaceAll("[^A-Za-z0-9_-]", "_");
        return safe.isEmpty() ? "Pages" : safe;
    }

    private static Map<String, Fingerprint> load(String prefix) {
        Path file = directory().resolve(prefix + ".json");
        if (Files.exists(file)) {
            return read(file);
        }
        try (InputStream stream = FingerprintStore.class.getClassLoader()
                .getResourceAsStream("lynx-fingerprints/" + prefix + ".json")) {
            return stream == null ? Map.of() : JSON.readValue(stream, FILE_TYPE);
        } catch (IOException e) {
            return Map.of();
        }
    }
}
