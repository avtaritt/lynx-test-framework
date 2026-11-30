package io.github.avtaritt.lynx.bdd;

import io.github.avtaritt.lynx.api.ApiResponse;
import io.github.avtaritt.lynx.core.ScenarioContext;
import io.github.avtaritt.lynx.ui.BrowserSession;
import org.assertj.core.api.SoftAssertions;

public class TestContext extends ScenarioContext {

    private final BrowserSession browser;
    private ApiResponse response;
    private SoftAssertions softly;

    public TestContext(BrowserSession browser) {
        this.browser = browser;
    }

    public BrowserSession getBrowser() {
        return browser;
    }

    public void setResponse(ApiResponse response) {
        this.response = response;
    }

    public synchronized SoftAssertions softly() {
        if (softly == null) {
            softly = new SoftAssertions();
        }
        return softly;
    }

    public synchronized void verifySoftChecks() {
        if (softly != null) {
            SoftAssertions pending = softly;
            softly = null;
            pending.assertAll();
        }
    }

    public ApiResponse getResponse() {
        if (response == null) {
            throw new IllegalStateException("No API response yet in this scenario. Did a When step call the API?");
        }
        return response;
    }
}
