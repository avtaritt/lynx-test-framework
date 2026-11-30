package io.github.avtaritt.lynx.bdd;

import io.github.avtaritt.lynx.api.ApiResponse;
import io.github.avtaritt.lynx.core.ScenarioContext;
import io.github.avtaritt.lynx.ui.BrowserSession;

public class TestContext extends ScenarioContext {

    private final BrowserSession browser;
    private ApiResponse response;

    public TestContext(BrowserSession browser) {
        this.browser = browser;
    }

    public BrowserSession getBrowser() {
        return browser;
    }

    public void setResponse(ApiResponse response) {
        this.response = response;
    }

    public ApiResponse getResponse() {
        if (response == null) {
            throw new IllegalStateException("No API response yet in this scenario. Did a When step call the API?");
        }
        return response;
    }
}
