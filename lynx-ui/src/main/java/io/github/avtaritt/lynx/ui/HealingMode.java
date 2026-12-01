package io.github.avtaritt.lynx.ui;

import io.github.avtaritt.lynx.core.LynxConfig;

import java.util.Locale;

public enum HealingMode {
    OFF, WARN, FAIL;

    private static final ThreadLocal<HealingMode> OVERRIDE = new ThreadLocal<>();

    public static HealingMode current() {
        HealingMode forced = OVERRIDE.get();
        return forced != null ? forced : configured();
    }

    public static HealingMode configured() {
        return LynxConfig.getOptional("ui.healing.mode")
                .map(String::strip)
                .filter(value -> !value.isEmpty())
                .map(value -> valueOf(value.toUpperCase(Locale.ROOT)))
                .orElse(onCi() ? FAIL : WARN);
    }

    public static boolean onCi() {
        return "true".equalsIgnoreCase(System.getenv("CI"));
    }

    public static void runWith(HealingMode mode, Runnable action) {
        HealingMode previous = OVERRIDE.get();
        OVERRIDE.set(mode);
        try {
            action.run();
        } finally {
            if (previous == null) {
                OVERRIDE.remove();
            } else {
                OVERRIDE.set(previous);
            }
        }
    }
}
