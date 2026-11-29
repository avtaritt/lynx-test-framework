package io.github.avtaritt.lynx.core.config;

import io.github.avtaritt.lynx.core.secrets.EnvKeys;
import io.github.avtaritt.lynx.core.secrets.Secrets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

/**
 * Central configuration for Lynx.
 *
 * <p>Ordinary values are resolved in this order, first match wins:
 * <ol>
 *     <li>JVM system property, for example {@code -Dbooker.baseUrl=...}</li>
 *     <li>Environment variable, for example {@code LYNX_BOOKER_BASEURL}</li>
 *     <li>A local, git-ignored {@code .env} file using the same names</li>
 *     <li>{@code lynx-<env>.properties} on the classpath</li>
 *     <li>{@code lynx.properties} on the classpath (defaults)</li>
 * </ol>
 *
 * <p>Secrets are read with {@link #findSecret(String)} or {@link #requireSecret(String)}.
 * These only look at environment variables and {@code .env}, never at property files,
 * so a secret can never be committed by accident.
 *
 * <p>The environment name comes from {@code -Dlynx.env} or {@code LYNX_ENV}, default {@code local}.
 */
public final class LynxConfig {

    private static final Logger LOG = LoggerFactory.getLogger(LynxConfig.class);
    static final String DEFAULTS_FILE = "lynx.properties";
    /** System property naming the environment: {@code -Dlynx.env=ci}. */
    static final String ENV_PROPERTY = "lynx.env";
    /** Key whose environment variable form is {@code LYNX_ENV}. */
    static final String ENV_VARIABLE_KEY = "env";
    static final String DEFAULT_ENV = "local";

    private static volatile LynxConfig instance;

    private final Properties systemProperties;
    private final Secrets secrets;
    private final Properties fileValues = new Properties();
    private final String environment;

    LynxConfig(Properties systemProperties, Secrets secrets, ClassLoader classLoader) {
        this.systemProperties = Objects.requireNonNull(systemProperties, "systemProperties");
        this.secrets = Objects.requireNonNull(secrets, "secrets");
        this.environment = resolveEnvironment();
        ClassLoader loader = classLoader != null ? classLoader : LynxConfig.class.getClassLoader();
        load(loader, DEFAULTS_FILE);
        load(loader, "lynx-" + environment + ".properties");
        LOG.info("Lynx configuration loaded for environment '{}'", environment);
    }

    /** The shared configuration for this test run. */
    public static LynxConfig get() {
        LynxConfig local = instance;
        if (local == null) {
            synchronized (LynxConfig.class) {
                local = instance;
                if (local == null) {
                    local = new LynxConfig(System.getProperties(), Secrets.defaults(),
                            Thread.currentThread().getContextClassLoader());
                    instance = local;
                }
            }
        }
        return local;
    }

    /** The environment name, such as {@code local} or {@code ci}. */
    public String environment() {
        return environment;
    }

    /** The value for the key, if set anywhere in the resolution order. Blank values count as unset. */
    public Optional<String> find(String key) {
        Optional<String> fromSystem = clean(systemProperties.getProperty(key));
        if (fromSystem.isPresent()) {
            return fromSystem;
        }
        Optional<String> fromEnvironment = secrets.find(key);
        if (fromEnvironment.isPresent()) {
            return fromEnvironment;
        }
        return clean(fileValues.getProperty(key));
    }

    /** The value for the key, or a clear error saying where to set it. */
    public String require(String key) {
        return find(key).orElseThrow(() -> new LynxConfigException(
                "Missing config value '" + key + "' for environment '" + environment + "'. Set it in "
                        + DEFAULTS_FILE + ", lynx-" + environment + ".properties, env var "
                        + EnvKeys.toEnvKey(key) + ", .env, or -D" + key + "."));
    }

    public String get(String key, String defaultValue) {
        return find(key).orElse(defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        return find(key).map(value -> parseInt(key, value)).orElse(defaultValue);
    }

    /** {@code true} only for the text "true" (any case); any other value is {@code false}. */
    public boolean getBoolean(String key, boolean defaultValue) {
        return find(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    /** A secret from environment variables or {@code .env} only. The value is remembered for masking. */
    public Optional<String> findSecret(String key) {
        return secrets.findSecret(key);
    }

    /** A required secret, or a clear error saying where to provide it (never a property file). */
    public String requireSecret(String key) {
        return findSecret(key).orElseThrow(() -> new LynxConfigException(
                "Missing secret '" + key + "'. Provide it as env var " + EnvKeys.toEnvKey(key)
                        + " (a GitHub Actions secret in CI) or in a local .env file. "
                        + "Secrets are never read from property files."));
    }

    /** Every secret value read so far, for masking in logs and reports. */
    public Set<String> secretValues() {
        return secrets.resolvedSecretValues();
    }

    private String resolveEnvironment() {
        return clean(systemProperties.getProperty(ENV_PROPERTY))
                .or(() -> secrets.find(ENV_VARIABLE_KEY))
                .orElse(DEFAULT_ENV);
    }

    private void load(ClassLoader loader, String resource) {
        try (InputStream in = loader.getResourceAsStream(resource)) {
            if (in == null) {
                LOG.debug("Config file '{}' not found on the classpath, skipping", resource);
                return;
            }
            Properties loaded = new Properties();
            loaded.load(in);
            fileValues.putAll(loaded);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + resource, e);
        }
    }

    private int parseInt(String key, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new LynxConfigException(
                    "Config value '" + key + "' must be a whole number but was '" + value + "'.");
        }
    }

    private static Optional<String> clean(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? Optional.empty() : Optional.of(stripped);
    }
}
