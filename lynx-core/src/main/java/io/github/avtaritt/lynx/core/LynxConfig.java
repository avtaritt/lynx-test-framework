package io.github.avtaritt.lynx.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

public final class LynxConfig {

    static final String DEFAULTS_FILE = "lynx.properties";
    private static final String DOT_ENV_FILE = ".env";
    private static final int MAX_PARENT_FOLDERS = 5;
    private static final List<SecretProvider> EXTRA_SECRET_PROVIDERS = new CopyOnWriteArrayList<>();
    private static volatile Source source;

    private LynxConfig() {
    }

    public static String get(String key) {
        return source().get(key);
    }

    public static Optional<String> getOptional(String key) {
        return source().getOptional(key);
    }

    public static String getOrDefault(String key, String defaultValue) {
        return source().getOrDefault(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        return source().getInt(key, defaultValue);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return source().getBoolean(key, defaultValue);
    }

    public static long getLong(String key, long defaultValue) {
        return getOptional(key).map(value -> parse(key, value, Long::parseLong)).orElse(defaultValue);
    }

    public static double getDouble(String key, double defaultValue) {
        return getOptional(key).map(value -> parse(key, value, Double::parseDouble)).orElse(defaultValue);
    }

    public static Duration getDuration(String key, Duration defaultValue) {
        return getOptional(key).map(value -> Duration.ofMillis(parse(key, value, Long::parseLong))).orElse(defaultValue);
    }

    public static List<String> getList(String key) {
        return getOptional(key).map(value -> Arrays.stream(value.split(","))
                        .map(String::strip)
                        .filter(item -> !item.isEmpty())
                        .toList())
                .orElse(List.of());
    }

    private static <T> T parse(String key, String value, Function<String, T> parser) {
        try {
            return parser.apply(value.strip());
        } catch (NumberFormatException e) {
            throw new ConfigException("Setting '" + key + "' must be a number but was '" + value + "'");
        }
    }

    public static String getSecret(String key) {
        return source().getSecret(key);
    }

    public static String getEnvironment() {
        return source().getEnvironment();
    }

    public static Set<String> getSecretValues() {
        return source().getSecretValues();
    }

    public static void addSecretProvider(SecretProvider provider) {
        EXTRA_SECRET_PROVIDERS.add(provider);
    }

    private static Source source() {
        Source local = source;
        if (local == null) {
            synchronized (LynxConfig.class) {
                local = source;
                if (local == null) {
                    local = new Source(System.getProperties(), System.getenv(), readDotEnv(Path.of("")),
                            Thread.currentThread().getContextClassLoader());
                    source = local;
                }
            }
        }
        return local;
    }

    static String toEnvKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Config key must not be blank");
        }
        return "LYNX_" + key.strip().replaceAll("[^A-Za-z0-9]", "_").toUpperCase(Locale.ROOT);
    }

    static Map<String, String> readDotEnv(Path start) {
        Path folder = start.toAbsolutePath();
        for (int level = 0; folder != null && level <= MAX_PARENT_FOLDERS; level++) {
            Path file = folder.resolve(DOT_ENV_FILE);
            if (Files.isRegularFile(file)) {
                try {
                    return parseDotEnv(Files.readAllLines(file, StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new UncheckedIOException("Could not read " + file, e);
                }
            }
            folder = folder.getParent();
        }
        return Map.of();
    }

    static Map<String, String> parseDotEnv(List<String> lines) {
        Map<String, String> values = new HashMap<>();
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
            values.put(line.substring(0, equals).strip(), unquote(line.substring(equals + 1).strip()));
        }
        return values;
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

    public static final class ConfigException extends RuntimeException {

        public ConfigException(String message) {
            super(message);
        }
    }

    static final class Source {

        private final Properties systemProperties;
        private final Map<String, String> environmentVariables;
        private final Map<String, String> dotEnv;
        private final Properties fileValues = new Properties();
        private final Set<String> secretValues = ConcurrentHashMap.newKeySet();
        private final String environment;

        Source(Properties systemProperties, Map<String, String> environmentVariables,
               Map<String, String> dotEnv, ClassLoader classLoader) {
            this.systemProperties = systemProperties;
            this.environmentVariables = Map.copyOf(environmentVariables);
            this.dotEnv = Map.copyOf(dotEnv);
            this.environment = clean(systemProperties.getProperty("lynx.env"))
                    .or(() -> fromEnvironment("env"))
                    .orElse("local");
            ClassLoader loader = classLoader != null ? classLoader : LynxConfig.class.getClassLoader();
            loadFile(loader, DEFAULTS_FILE);
            loadFile(loader, "lynx-" + environment + ".properties");
        }

        Optional<String> getOptional(String key) {
            return clean(systemProperties.getProperty(key))
                    .or(() -> fromEnvironment(key))
                    .or(() -> clean(fileValues.getProperty(key)));
        }

        String get(String key) {
            return getOptional(key).orElseThrow(() -> new ConfigException(
                    "Missing config value '" + key + "' for environment '" + environment + "'. Set it in "
                            + DEFAULTS_FILE + ", env var " + toEnvKey(key) + ", .env, or -D" + key + "."));
        }

        String getOrDefault(String key, String defaultValue) {
            return getOptional(key).orElse(defaultValue);
        }

        int getInt(String key, int defaultValue) {
            return getOptional(key).map(value -> {
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new ConfigException(
                            "Config value '" + key + "' must be a whole number but was '" + value + "'.");
                }
            }).orElse(defaultValue);
        }

        boolean getBoolean(String key, boolean defaultValue) {
            return getOptional(key).map(Boolean::parseBoolean).orElse(defaultValue);
        }

        String getSecret(String key) {
            Optional<String> value = fromEnvironment(key);
            for (int i = 0; value.isEmpty() && i < EXTRA_SECRET_PROVIDERS.size(); i++) {
                value = EXTRA_SECRET_PROVIDERS.get(i).getSecret(key).flatMap(LynxConfig::clean);
            }
            String secret = value.orElseThrow(() -> new ConfigException(
                    "Missing secret '" + key + "'. Provide it as env var " + toEnvKey(key)
                            + " (a GitHub Actions secret in CI) or in a local .env file. "
                            + "Secrets are never read from property files."));
            secretValues.add(secret);
            return secret;
        }

        String getEnvironment() {
            return environment;
        }

        Set<String> getSecretValues() {
            return Set.copyOf(secretValues);
        }

        private Optional<String> fromEnvironment(String key) {
            String envKey = toEnvKey(key);
            return clean(environmentVariables.get(envKey)).or(() -> clean(dotEnv.get(envKey)));
        }

        private void loadFile(ClassLoader loader, String resource) {
            try (InputStream in = loader.getResourceAsStream(resource)) {
                if (in != null) {
                    fileValues.load(in);
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Could not read " + resource, e);
            }
        }
    }

    private static Optional<String> clean(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(value.strip());
    }
}
