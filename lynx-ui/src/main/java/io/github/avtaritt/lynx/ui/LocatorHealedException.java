package io.github.avtaritt.lynx.ui;

import java.util.Locale;

public class LocatorHealedException extends RuntimeException {

    private final transient HealEvent event;

    public LocatorHealedException(HealEvent event) {
        super(String.format(Locale.ROOT,
                "Locator %s [%s] no longer matches anything. Lynx found a likely replacement (score %.2f): %s. "
                        + "Update the locator in the page class. Self-healing is in fail mode here; "
                        + "set ui.healing.mode=warn to carry on with a warning instead.",
                event.locatorName(), event.original(), event.score(), event.suggested()));
        this.event = event;
    }

    public HealEvent event() {
        return event;
    }
}
