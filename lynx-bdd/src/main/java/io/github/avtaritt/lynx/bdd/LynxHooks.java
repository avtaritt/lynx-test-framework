package io.github.avtaritt.lynx.bdd;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;
import io.github.avtaritt.lynx.ui.BrowserSession;

import java.util.List;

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

    @After(order = 30000)
    public void verifySoftChecks() {
        context.verifySoftChecks();
    }

    @After(order = 20000)
    public void runCleanups(Scenario scenario) {
        List<String> problems = context.runCleanups();
        if (!problems.isEmpty()) {
            scenario.attach(String.join("\n", problems), "text/plain", "Cleanup problems");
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
