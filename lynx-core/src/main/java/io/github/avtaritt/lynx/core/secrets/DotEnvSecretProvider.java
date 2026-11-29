package io.github.avtaritt.lynx.core.secrets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads values from a local {@code .env} file, for convenience when running on a
 * developer machine. The file uses the same names as environment variables
 * ({@code LYNX_BOOKER_BASEURL=...}) and must never be committed.
 *
 * <p>Supported syntax: {@code NAME=value}, blank lines, {@code #} comments,
 * an optional {@code export } prefix, and values in single or double quotes.
 */
public final class DotEnvSecretProvider implements SecretProvider {

    private static final Logger LOG = LoggerFactory.getLogger(DotEnvSecretProvider.class);
    static final String FILE_NAME = ".env";
    private static final int MAX_PARENT_LEVELS = 5;

    private final Map<String, String> values;

    private DotEnvSecretProvider(Map<String, String> values) {
        this.values = Map.copyOf(values);
    }

    /** A provider with no values, used when no {@code .env} file exists. */
    public static DotEnvSecretProvider empty() {
        return new DotEnvSecretProvider(Map.of());
    }

    /** Loads the given file, or returns an empty provider if it does not exist. */
    public static DotEnvSecretProvider load(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            return empty();
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            LOG.debug("Loaded {} for local configuration", file.toAbsolutePath());
            return parse(lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    /**
     * Looks for {@code .env} in the start folder and up to five parent folders,
     * so tests run from a module folder still find the file at the repo root.
     */
    public static DotEnvSecretProvider discover(Path start) {
        Path dir = start == null ? null : start.toAbsolutePath();
        for (int level = 0; dir != null && level <= MAX_PARENT_LEVELS; level++) {
            Path candidate = dir.resolve(FILE_NAME);
            if (Files.isRegularFile(candidate)) {
                return load(candidate);
            }
            dir = dir.getParent();
        }
        return empty();
    }

    /** Discovers {@code .env} starting from the current working folder. */
    public static DotEnvSecretProvider discover() {
        return discover(Path.of(""));
    }

    static DotEnvSecretProvider parse(List<String> lines) {
        Map<String, String> parsed = new HashMap<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).strip();
            }
            int equals = line.indexOf('=');
            if (equals <= 0) {
                continue;
            }
            String name = line.substring(0, equals).strip();
            String value = unquote(line.substring(equals + 1).strip());
            parsed.put(name, value);
        }
        return new DotEnvSecretProvider(parsed);
    }

    private static String unquote(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' || first == '\'') && first == last) {
                return value.substring(1, value.length() - 1);
            }
        }
        int comment = value.indexOf(" #");
        return comment >= 0 ? value.substring(0, comment).strip() : value;
    }

    @Override
    public Optional<String> find(String key) {
        return Optional.ofNullable(values.get(EnvKeys.toEnvKey(key)));
    }
}
