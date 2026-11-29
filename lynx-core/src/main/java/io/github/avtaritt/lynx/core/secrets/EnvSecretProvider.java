package io.github.avtaritt.lynx.core.secrets;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Reads values from {@code LYNX_*} environment variables. */
public final class EnvSecretProvider implements SecretProvider {

    private final Map<String, String> environment;

    /** Uses the real process environment. */
    public EnvSecretProvider() {
        this(System.getenv());
    }

    /** Uses the given variables instead of the real environment. Useful in tests. */
    public EnvSecretProvider(Map<String, String> environment) {
        this.environment = Map.copyOf(Objects.requireNonNull(environment, "environment"));
    }

    @Override
    public Optional<String> find(String key) {
        return Optional.ofNullable(environment.get(EnvKeys.toEnvKey(key)));
    }
}
