package io.github.avtaritt.lynx.bdd;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;
import io.github.avtaritt.lynx.ui.BrowserSession;

public class LynxHooks {

    private final TestContext context;

    public LynxHooks(TestContext context) {
        this.context = context;
    }

    @AfterStep("@screenshots")
    public void takeScreenshotAfterEachStep(Scenario scenario) {
        BrowserSession browser = context.getBrowser();
        if (browser.isStarted()) {
            try {
                scenario.attach(browser.takeScreenshot(), "image/png", "Screenshot");
            } catch (RuntimeException ignored) {
            }
        }
    }

    @After
    public void closeBrowser(Scenario scenario) {
        BrowserSession browser = context.getBrowser();
        if (!browser.isStarted()) {
            return;
        }
        try {
            if (scenario.isFailed()) {
                scenario.attach(browser.takeScreenshot(), "image/png", "Screenshot on failure");
                scenario.attach(browser.getCurrentUrl(), "text/plain", "Page address on failure");
            }
        } catch (RuntimeException ignored) {
        } finally {
            browser.quit();
        }
    }
}
