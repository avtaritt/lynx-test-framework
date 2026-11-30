package io.github.avtaritt.lynx.bdd;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.avtaritt.lynx.ui.BasePage;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonSteps {

    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    @Then("the response status is {int}")
    public void verifyResponseStatus(int expectedStatus) {
        context.getResponse().verifyStatus(expectedStatus);
    }

    @Then("the response field {string} is {string}")
    public void verifyResponseField(String jsonPath, String expected) {
        context.getResponse().verifyValue(jsonPath, expected);
    }

    @Then("the response has these values:")
    public void verifyResponseValues(Map<String, String> expected) {
        context.getResponse().verifyValues(expected);
    }

    @Then("the response field {string} is the number {int}")
    public void verifyResponseNumber(String jsonPath, int expected) {
        context.getResponse().verifyValue(jsonPath, expected);
    }

    @Then("the response field {string} is present")
    public void verifyResponseFieldPresent(String jsonPath) {
        context.getResponse().verifyValuePresent(jsonPath);
    }

    @Then("the response header {string} contains {string}")
    public void verifyResponseHeaderContains(String name, String expectedPart) {
        context.getResponse().verifyHeaderContains(name, expectedPart);
    }

    @Then("the response body contains {string}")
    public void verifyResponseBodyContains(String expectedPart) {
        context.getResponse().verifyBodyContains(expectedPart);
    }

    @Then("the response arrives within {int} ms")
    public void verifyResponseTime(int maxMs) {
        context.getResponse().verifyResponseTimeBelow(maxMs);
    }

    @Then("the response matches the schema {string}")
    public void verifyResponseSchema(String schemaFile) {
        context.getResponse().verifyMatchesSchema(schemaFile);
    }

    @Then("the page title is {string}")
    public void verifyPageTitle(String expectedTitle) {
        assertThat(currentPage().getTitle()).isEqualTo(expectedTitle);
    }

    @Then("the address bar contains {string}")
    public void verifyAddressContains(String expectedText) {
        assertThat(currentPage().getCurrentUrl()).contains(expectedText);
    }

    @When("I reload the page")
    public void reloadPage() {
        currentPage().refresh();
    }

    @When("I go back")
    public void goBack() {
        currentPage().goBack();
    }

    @When("I go forward")
    public void goForward() {
        currentPage().goForward();
    }

    private BasePage currentPage() {
        return new BasePage(context.getBrowser().getDriver()) {
        };
    }
}
