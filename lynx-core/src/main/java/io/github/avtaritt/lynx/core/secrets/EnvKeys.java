package io.github.avtaritt.lynx.core.secrets;

import java.util.Locale;

/** Converts dotted Lynx keys to environment variable names. */
public final class EnvKeys {

    private static final String PREFIX = "LYNX_";

    private EnvKeys() {
    }

    /**
     * {@code booker.baseUrl} becomes {@code LYNX_BOOKER_BASEURL};
     * {@code ui.timeout-ms} becomes {@code LYNX_UI_TIMEOUT_MS}.
     */
    public static String toEnvKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Config key must not be blank");
        }
        return PREFIX + key.trim().replaceAll("[^A-Za-z0-9]", "_").toUpperCase(Locale.ROOT);
    }
}
