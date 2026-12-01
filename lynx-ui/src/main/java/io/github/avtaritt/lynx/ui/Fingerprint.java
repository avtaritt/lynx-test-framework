package io.github.avtaritt.lynx.ui;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Fingerprint(String locator, String tag, String id, String name, String type, String text,
                          String classes, String placeholder, String ariaLabel, String title, String href,
                          String role, String testId, String label, String parent, String path) {

    public Fingerprint {
        locator = clean(locator);
        tag = clean(tag);
        id = clean(id);
        name = clean(name);
        type = clean(type);
        text = clean(text);
        classes = clean(classes);
        placeholder = clean(placeholder);
        ariaLabel = clean(ariaLabel);
        title = clean(title);
        href = clean(href);
        role = clean(role);
        testId = clean(testId);
        label = clean(label);
        parent = clean(parent);
        path = clean(path);
    }

    static Fingerprint from(String locator, Map<?, ?> values) {
        return new Fingerprint(locator, value(values, "tag"), value(values, "id"), value(values, "name"),
                value(values, "type"), value(values, "text"), value(values, "classes"),
                value(values, "placeholder"), value(values, "ariaLabel"), value(values, "title"),
                value(values, "href"), value(values, "role"), value(values, "testId"), value(values, "label"),
                value(values, "parent"), value(values, "path"));
    }

    String effectiveType() {
        return type.isEmpty() && tag.equals("input") ? "text" : type;
    }

    private static String value(Map<?, ?> values, String key) {
        Object value = values.get(key);
        return value == null ? "" : value.toString();
    }

    private static String clean(String value) {
        return value == null ? "" : value.replaceAll("\\s+", " ").strip();
    }
}
