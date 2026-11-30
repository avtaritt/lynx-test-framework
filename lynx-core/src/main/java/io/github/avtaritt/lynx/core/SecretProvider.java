package io.github.avtaritt.lynx.core;

import java.util.Optional;

@FunctionalInterface
public interface SecretProvider {

    Optional<String> getSecret(String key);
}
