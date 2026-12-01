package io.github.avtaritt.lynx.ui;

import java.util.Locale;

public record HealEvent(String locatorName, String original, String suggested, double score, double runnerUp,
                        HealingMode mode, String page) {

    public String describe() {
        return String.format(Locale.ROOT, "%s: %s no longer matches; healed to %s (score %.2f, next best %.2f) on %s",
                locatorName, original, suggested, score, runnerUp, page);
    }

    static String describe(Locator locator) {
        return locator.type().name().toLowerCase(Locale.ROOT).replace('_', '-') + "=" + locator.value();
    }
}
