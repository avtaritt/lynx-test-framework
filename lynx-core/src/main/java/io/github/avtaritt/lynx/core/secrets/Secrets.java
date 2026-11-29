package io.github.avtaritt.lynx.core.secrets;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Asks a list of {@link SecretProvider}s in order and returns the first value found.
 *
 * <p>Values read through {@link #findSecret(String)} are remembered, so logging and
 * reporting code can mask them later with {@link Masking#redact}.
 */
public final class Secrets {

    private final List<SecretProvider> providers;
    private final Set<String> resolvedSecretValues = ConcurrentHashMap.newKeySet();

    public Secrets(List<SecretProvider> providers) {
        this.providers = List.copyOf(Objects.requireNonNull(providers, "providers"));
    }

    /** Environment variables first, then a {@code .env} file found from the working folder. */
    public static Secrets defaults() {
        return new Secrets(List.of(new EnvSecretProvider(), DotEnvSecretProvider.discover(Path.of(""))));
    }

    /** First non-blank value from the providers, trimmed. Not recorded as a secret. */
    public Optional<String> find(String key) {
        for (SecretProvider provider : providers) {
            Optional<String> value = provider.find(key)
                    .map(String::strip)
                    .filter(v -> !v.isEmpty());
            if (value.isPresent()) {
                return value;
            }
        }
        return Optional.empty();
    }

    /** Like {@link #find(String)}, but the value is remembered so it can be masked later. */
    public Optional<String> findSecret(String key) {
        Optional<String> value = find(key);
        value.ifPresent(resolvedSecretValues::add);
        return value;
    }

    /** Every secret value handed out so far, for masking in logs and reports. */
    public Set<String> resolvedSecretValues() {
        return Set.copyOf(resolvedSecretValues);
    }
}
