package io.github.avtaritt.lynx.ui;

import org.openqa.selenium.By;

import java.util.Arrays;
import java.util.Objects;

public record Locator(String name, Type type, String value) {

    public enum Type { ID, CSS, XPATH, NAME, CLASS_NAME, TAG, LINK_TEXT, PARTIAL_LINK_TEXT }

    public Locator {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(value, "value");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Locator name must not be blank");
        }
    }

    public static Locator id(String name, String id) {
        return new Locator(name, Type.ID, id);
    }

    public static Locator css(String name, String selector) {
        return new Locator(name, Type.CSS, selector);
    }

    public static Locator xpath(String name, String expression) {
        return new Locator(name, Type.XPATH, expression);
    }

    public static Locator name(String name, String nameAttribute) {
        return new Locator(name, Type.NAME, nameAttribute);
    }

    public static Locator className(String name, String className) {
        return new Locator(name, Type.CLASS_NAME, className);
    }

    public static Locator tag(String name, String tagName) {
        return new Locator(name, Type.TAG, tagName);
    }

    public static Locator linkText(String name, String text) {
        return new Locator(name, Type.LINK_TEXT, text);
    }

    public static Locator partialLinkText(String name, String text) {
        return new Locator(name, Type.PARTIAL_LINK_TEXT, text);
    }

    public static Locator text(String name, String visibleText) {
        return xpath(name, "//*[normalize-space(text())=" + xpathLiteral(visibleText) + "]");
    }

    public Locator with(Object... values) {
        Object[] safe = new Object[values.length];
        for (int i = 0; i < values.length; i++) {
            safe[i] = type == Type.XPATH && values[i] instanceof String text ? xpathLiteral(text) : values[i];
        }
        return new Locator(name + "(" + String.join(", ", Arrays.stream(values).map(String::valueOf).toList()) + ")",
                type, String.format(value, safe));
    }

    public By by() {
        return switch (type) {
            case ID -> By.id(value);
            case CSS -> By.cssSelector(value);
            case XPATH -> By.xpath(value);
            case NAME -> By.name(value);
            case CLASS_NAME -> By.className(value);
            case TAG -> By.tagName(value);
            case LINK_TEXT -> By.linkText(value);
            case PARTIAL_LINK_TEXT -> By.partialLinkText(value);
        };
    }

    public static String xpathLiteral(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }
        if (!text.contains("\"")) {
            return "\"" + text + "\"";
        }
        return "concat('" + text.replace("'", "', \"'\", '") + "')";
    }

    @Override
    public String toString() {
        return name + " [" + by() + "]";
    }
}
