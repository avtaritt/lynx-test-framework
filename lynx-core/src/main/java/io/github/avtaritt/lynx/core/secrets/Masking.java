package io.github.avtaritt.lynx.core.secrets;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Hides secret values before they reach logs or reports. */
public final class Masking {

    public static final String MASK = "****";

    /** Values shorter than this are not redacted from text, to avoid masking common words. */
    static final int MIN_REDACT_LENGTH = 4;

    private Masking() {
    }

    /** Returns {@code ****} for any non-null value, or null for null. */
    public static String mask(String value) {
        return value == null ? null : MASK;
    }

    /**
     * Replaces every occurrence of the given secret values in the text with {@code ****}.
     * Longer values are replaced first, so a secret that contains another is fully hidden.
     */
    public static String redact(String text, Collection<String> secretValues) {
        if (text == null || secretValues == null || secretValues.isEmpty()) {
            return text;
        }
        List<String> ordered = secretValues.stream()
                .filter(Objects::nonNull)
                .filter(v -> v.length() >= MIN_REDACT_LENGTH)
                .sorted(Comparator.comparingInt(String::length).reversed())
                .toList();
        String result = text;
        for (String secret : ordered) {
            result = result.replace(secret, MASK);
        }
        return result;
    }
}
