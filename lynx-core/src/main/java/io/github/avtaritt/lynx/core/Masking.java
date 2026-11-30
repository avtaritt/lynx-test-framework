package io.github.avtaritt.lynx.core;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

public final class Masking {

    public static final String MASK = "****";
    static final int MIN_SECRET_LENGTH = 4;

    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            "authorization", "proxy-authorization", "cookie", "set-cookie", "x-api-key");

    private static final Pattern SENSITIVE_JSON_FIELD = Pattern.compile(
            "(\"(?:password|passwd|token|accessToken|refreshToken|apiKey|api_key|secret|clientSecret)\"\\s*:\\s*)\"[^\"]*\"",
            Pattern.CASE_INSENSITIVE);

    private Masking() {
    }

    public static String mask(String value) {
        return value == null ? null : MASK;
    }

    public static String maskSecrets(String text, Collection<String> secrets) {
        if (text == null || secrets == null || secrets.isEmpty()) {
            return text;
        }
        String result = text;
        for (String secret : secrets.stream()
                .filter(Objects::nonNull)
                .filter(value -> value.length() >= MIN_SECRET_LENGTH)
                .sorted(Comparator.comparingInt(String::length).reversed())
                .toList()) {
            result = result.replace(secret, MASK);
        }
        return result;
    }

    public static String maskHeader(String name, String value) {
        if (name != null && SENSITIVE_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
            return MASK;
        }
        return value;
    }

    public static String maskJsonFields(String json) {
        if (json == null || json.isEmpty()) {
            return "";
        }
        return SENSITIVE_JSON_FIELD.matcher(json).replaceAll("$1\"" + MASK + "\"");
    }
}
