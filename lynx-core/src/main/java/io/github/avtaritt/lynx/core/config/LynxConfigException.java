package io.github.avtaritt.lynx.core.config;

/** Thrown when a configuration value is missing or invalid. */
public class LynxConfigException extends RuntimeException {

    public LynxConfigException(String message) {
        super(message);
    }
}
