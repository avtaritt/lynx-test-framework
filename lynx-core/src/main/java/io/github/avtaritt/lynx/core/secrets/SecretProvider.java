package io.github.avtaritt.lynx.core.secrets;

import java.util.Optional;

/**
 * A source of configuration values that may be secret, such as environment
 * variables, a local {@code .env} file, or a vault.
 *
 * <p>Implementations receive the dotted Lynx key (for example {@code ai.apiKey})
 * and decide how to look it up. Return {@link Optional#empty()} when the key is
 * unknown, so the next provider can be asked.
 */
@FunctionalInterface
public interface SecretProvider {

    Optional<String> find(String key);
}
