package io.github.avtaritt.lynx.examples.stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.avtaritt.lynx.examples.steps.ApiSteps;
import io.github.avtaritt.lynx.examples.steps.UiSteps;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class UiStepDefinitions {

    private final UiSteps ui;
    private final ApiSteps api;
    private String confirmation;

    public UiStepDefinitions(UiSteps ui, ApiSteps api) {
        this.ui = ui;
        this.api = api;
    }

    @Given("I open the shop home page")
    public void openShopHomePage() {
        ui.openShopHomePage();
    }

    @Then("the page heading is {string}")
    public void verifyPageHeading(String heading) {
        ui.verifyPageHeading(heading);
    }

    @Then("the product {string} is shown with its picture")
    public void verifyProductShownWithPicture(String productName) {
        ui.verifyProductShownWithPicture(productName);
    }

    @When("I hover over the product {string}")
    public void hoverOverProduct(String productName) {
        ui.hoverOverProduct(productName);
    }

    @Then("the hint {string} is shown")
    public void verifyHint(String hint) {
        ui.verifyHint(hint);
    }

    @When("I scroll to the page controls")
    public void scrollToPageControls() {
        ui.scrollToPageControls();
    }

    @Then("the total number of products matches the product API")
    public void verifyTotalMatchesProductApi() {
        ui.verifyTotalProductCount(api.getProductNames("").size());
    }

    @When("I open the details of {string}")
    public void openProductDetails(String productName) {
        ui.openProductDetails(productName);
    }

    @Then("the details show the name {string} and the price {string}")
    public void verifyProductDetails(String productName, String price) {
        ui.verifyProductDetails(productName, price);
    }

    @When("I close the product details")
    public void closeProductDetails() {
        ui.closeProductDetails();
    }

    @Then("the product details are closed")
    public void verifyProductDetailsClosed() {
        ui.verifyProductDetailsClosed();
    }

    @When("I search the shop for {string}")
    public void searchShop(String term) {
        ui.searchShop(term);
    }

    @Then("the search heading shows {string}")
    public void verifySearchHeading(String term) {
        ui.verifySearchHeading(term);
    }

    @Then("the shown products match the product API search for {string}")
    public void verifyShownProductsMatchApi(String term) {
        ui.verifyShownProducts(api.getProductNames(term));
    }

    @Then("the search says {string}")
    public void verifySearchMessage(String message) {
        ui.verifySearchMessage(message);
    }

    @Then("no products are shown")
    public void verifyNoProductsShown() {
        ui.verifyNoProductsShown();
    }

    @Given("I open the shop login page")
    public void openShopLoginPage() {
        ui.openShopLoginPage();
    }

    @When("I log in to the shop as {string} with password {string}")
    public void loginToShop(String email, String password) {
        ui.loginToShop(email, password);
    }

    @Given("I am logged in to the shop as a new customer")
    public void loginAsNewCustomer() {
        api.registerNewCustomer();
        ui.loginToShopAndWait(api.getCustomerEmail(), api.getCustomerPassword());
    }

    @Then("the shop login error {string} is shown")
    public void verifyShopLoginError(String message) {
        ui.verifyShopLoginError(message);
    }

    @Then("I am still on the shop login page")
    public void verifyStillOnShopLoginPage() {
        ui.verifyStillOnShopLoginPage();
    }

    @Then("the shop password field hides what I type")
    public void verifyShopPasswordHidden() {
        ui.verifyShopPasswordHidden();
    }

    @Then("the account menu shows my email")
    public void verifyAccountShowsEmail() {
        ui.verifyLoggedInAs(api.getCustomerEmail());
    }

    @When("I log out of the shop")
    public void logoutOfShop() {
        ui.logoutOfShop();
    }

    @Then("the account menu offers the login option")
    public void verifyLoginOptionOffered() {
        ui.verifyLoginOptionOffered();
    }

    @When("I add {string} to the basket")
    public void addToBasket(String productName) {
        confirmation = ui.addToBasket(productName);
    }

    @Then("the confirmation {string} is shown")
    public void verifyConfirmation(String expected) {
        assertThat(confirmation).isEqualTo(expected);
    }

    @Then("the basket counter shows {int}")
    public void verifyBasketCounter(int expected) {
        ui.verifyBasketCounter(expected);
    }

    @When("I open the basket")
    public void openBasket() {
        ui.openBasket();
    }

    @Then("the basket contains only {string}")
    public void verifyBasketContainsOnly(String productName) {
        ui.verifyBasketContainsOnly(productName);
    }

    @Then("the basket total is {string}")
    public void verifyBasketTotal(String total) {
        ui.verifyBasketTotal(total);
    }

    @Given("I open the practice page {string}")
    public void openPracticePage(String path) {
        ui.openPracticePage(path);
    }

    @When("I type the username {string} {string} and the password {string}")
    public void typeLogin(String username, String how, String password) {
        ui.typeUsername(username, how);
        ui.typePassword(password);
    }

    @When("I press the login button")
    public void pressLoginButton() {
        ui.pressLoginButton();
    }

    @Then("the flash message says {string}")
    public void verifyFlashMessage(String message) {
        ui.verifyFlashMessage(message);
    }

    @Then("the secure area greets {string}")
    public void verifySecureAreaUser(String username) {
        ui.verifySecureAreaUser(username);
    }

    @When("I type {string} into the username field")
    public void typeUsername(String text) {
        ui.typeUsername(text, "normally");
    }

    @When("I clear the username field with the keyboard")
    public void clearUsername() {
        ui.clearUsernameWithKeyboard();
    }

    @Then("the username field holds {string}")
    public void verifyUsername(String expected) {
        ui.verifyUsernameValue(expected);
    }

    @Then("the username field is empty")
    public void verifyUsernameEmpty() {
        ui.verifyUsernameValue("");
    }

    @When("I copy the username into the password field")
    public void copyUsernameIntoPassword() {
        ui.copyUsernameIntoPassword();
    }

    @Then("the password field holds {string}")
    public void verifyPassword(String expected) {
        ui.verifyPasswordValue(expected);
    }

    @When("I paste {string} into the username field")
    public void pasteIntoUsername(String text) {
        ui.pasteIntoUsername(text);
    }

    @When("I press {string} in the key field")
    public void pressKeyInKeyField(String keyName) {
        ui.pressKeyInKeyField(keyName);
    }

    @When("I press {string} on the page")
    public void pressKeyOnPage(String keyName) {
        ui.pressKeyOnPage(keyName);
    }

    @Then("the result says {string}")
    public void verifyResult(String expected) {
        ui.verifyResult(expected);
    }

    @When("I tick checkbox {int}")
    public void tickCheckbox(int number) {
        ui.tickCheckbox(number);
    }

    @When("I clear checkbox {int}")
    public void clearCheckbox(int number) {
        ui.clearCheckbox(number);
    }

    @Then("checkbox {int} is ticked")
    public void verifyCheckboxTicked(int number) {
        ui.verifyCheckbox(number, true);
    }

    @Then("checkbox {int} is not ticked")
    public void verifyCheckboxNotTicked(int number) {
        ui.verifyCheckbox(number, false);
    }

    @Then("the dropdown offers {string}")
    public void verifyDropdownOptions(String options) {
        ui.verifyDropdownOptions(toList(options));
    }

    @When("I choose {string} from the dropdown by text")
    public void chooseByText(String text) {
        ui.chooseFromDropdownByText(text);
    }

    @When("I choose {string} from the dropdown by value")
    public void chooseByValue(String value) {
        ui.chooseFromDropdownByValue(value);
    }

    @When("I choose number {int} from the dropdown")
    public void chooseByPosition(int index) {
        ui.chooseFromDropdownByPosition(index);
    }

    @Then("the dropdown shows {string}")
    public void verifyDropdownShows(String expected) {
        ui.verifyDropdownShows(expected);
    }

    @When("I choose {string} from the multi-select list")
    public void chooseFromMultiSelect(String options) {
        ui.chooseFromMultiSelect(toList(options));
    }

    @When("I clear the multi-select list")
    public void clearMultiSelect() {
        ui.clearMultiSelect();
    }

    @Then("the multi-select list shows {string}")
    public void verifyMultiSelect(String expected) {
        ui.verifyMultiSelectShows(toList(expected));
    }

    @Then("the multi-select list shows nothing")
    public void verifyMultiSelectEmpty() {
        ui.verifyMultiSelectShows(List.of());
    }

    @When("I choose {string} from the fruit list")
    public void chooseFruit(String fruit) {
        ui.chooseFruit(fruit);
    }

    @When("I upload a file called {string}")
    public void uploadFile(String fileName) {
        ui.uploadNewFile(fileName);
    }

    @Then("the upload page lists {string}")
    public void verifyUploadedFile(String fileName) {
        ui.verifyUploadedFile(fileName);
    }

    @Then("the middle frame says {string}")
    public void verifyMiddleFrame(String expected) {
        assertThat(ui.readMiddleFrame()).isEqualTo(expected);
    }

    @Then("the left frame says {string}")
    public void verifyLeftFrame(String expected) {
        assertThat(ui.readLeftFrame()).isEqualTo(expected);
    }

    @Then("the bottom frame says {string}")
    public void verifyBottomFrame(String expected) {
        assertThat(ui.readBottomFrame()).isEqualTo(expected);
    }

    @When("I type {string} into the inline frame")
    public void typeIntoInlineFrame(String text) {
        ui.typeIntoInlineFrame(text);
    }

    @Then("the inline frame says {string} and holds {string}")
    public void verifyInlineFrame(String text, String value) {
        ui.verifyInlineFrame(text, value);
    }

    @Then("the frame inside the shadow root says {string}")
    public void verifyFrameInShadowRoot(String expected) {
        ui.verifyFrameInShadowRoot(expected);
    }

    @When("I click the button inside the nested shadow roots")
    public void clickButtonInShadowRoots() {
        ui.clickButtonInNestedShadowRoots();
    }

    @Then("the shadow result is {string}")
    public void verifyShadowResult(String expected) {
        ui.verifyShadowResult(expected);
    }

    @Then("the closed shadow root says {string}")
    public void verifyClosedShadowText(String expected) {
        ui.verifyClosedShadowText(expected);
    }

    @When("I type {string} into the closed shadow root")
    public void typeIntoClosedShadowRoot(String text) {
        ui.typeIntoClosedShadowRoot(text);
    }

    @Then("the closed shadow root input holds {string}")
    public void verifyClosedShadowInput(String expected) {
        ui.verifyClosedShadowInput(expected);
    }

    @When("I click the link that opens a new tab")
    public void clickNewTabLink() {
        ui.clickNewTabLink();
    }

    @Then("the number of open tabs is {int}")
    public void verifyTabCount(int expected) {
        ui.verifyTabCount(expected);
    }

    @When("I switch to the tab titled {string}")
    public void switchToTabTitled(String title) {
        ui.switchToTabTitled(title);
    }

    @Then("the tab heading is {string}")
    public void verifyTabHeading(String expected) {
        ui.verifyTabHeading(expected);
    }

    @When("I close the tab")
    public void closeTab() {
        ui.closeTab();
    }

    @When("I open the practice page {string} in a new tab")
    public void openInNewTab(String path) {
        ui.openPracticePageInNewTab(path);
    }

    @When("I switch to the newest tab")
    public void switchToNewestTab() {
        ui.goToNewestTab();
    }

    @When("I switch to the main tab")
    public void switchToMainTab() {
        ui.goToMainTab();
    }

    @When("I click the button {string}")
    public void clickButton(String text) {
        ui.clickButton(text);
    }

    @Then("the alert says {string} and I accept it")
    public void verifyAlertAndAccept(String expected) {
        assertThat(ui.readAlertWithoutClosing()).isEqualTo(expected);
        assertThat(ui.readAndAcceptAlert()).isEqualTo(expected);
    }

    @Then("the alert says {string} and I dismiss it")
    public void verifyAlertAndDismiss(String expected) {
        assertThat(ui.readAndDismissAlert()).isEqualTo(expected);
    }

    @When("I answer the prompt with {string}")
    public void answerPrompt(String answer) {
        ui.answerPrompt(answer);
    }

    @When("I right click the hot spot")
    public void rightClickHotSpot() {
        ui.rightClickHotSpot();
    }

    @When("I accept all cookies")
    public void acceptAllCookies() {
        ui.acceptAllCookies();
    }

    @Then("the consent status is {string}")
    public void verifyConsentStatus(String expected) {
        ui.verifyConsentStatus(expected);
    }

    @Then("the browser cookie {string} is {string}")
    public void verifyBrowserCookie(String name, String value) {
        ui.verifyBrowserCookie(name, value);
    }

    @When("I set the browser cookie {string} to {string}")
    public void setBrowserCookie(String name, String value) {
        ui.setBrowserCookie(name, value);
    }

    @When("I delete the browser cookie {string}")
    public void deleteBrowserCookie(String name) {
        ui.removeBrowserCookie(name);
    }

    @When("I delete all browser cookies")
    public void deleteAllBrowserCookies() {
        ui.removeAllBrowserCookies();
    }

    @Then("the cookie banner is shown")
    public void verifyCookieBannerShown() {
        ui.verifyCookieBanner(true);
    }

    @Then("the cookie banner is not shown")
    public void verifyCookieBannerHidden() {
        ui.verifyCookieBanner(false);
    }

    @When("I press start")
    public void pressStart() {
        ui.pressStart();
    }

    @Then("after an explicit wait the page says {string}")
    public void verifyAfterExplicitWait(String expected) {
        ui.verifyFinishAfterExplicitWait(expected);
    }

    @Then("after a fluent wait the page says {string}")
    public void verifyAfterFluentWait(String expected) {
        ui.verifyFinishAfterFluentWait(expected);
    }

    @Then("after an implicit wait the page says {string}")
    public void verifyAfterImplicitWait(String expected) {
        ui.verifyFinishAfterImplicitWait(expected);
    }

    @Then("the text field is disabled")
    public void verifyTextFieldDisabled() {
        ui.verifyTextFieldEnabled(false);
    }

    @Then("the text field is enabled")
    public void verifyTextFieldEnabled() {
        ui.verifyTextFieldEnabled(true);
    }

    @When("I enable the text field")
    public void enableTextField() {
        ui.enableTextField();
    }

    @Then("the controls message is {string}")
    public void verifyControlsMessage(String expected) {
        ui.verifyControlsMessage(expected);
    }

    @When("I type {string} into the text field")
    public void typeIntoTextField(String text) {
        ui.typeIntoTextField(text);
    }

    @Then("the text field holds {string}")
    public void verifyTextFieldValue(String expected) {
        ui.verifyTextFieldValue(expected);
    }

    @When("I add {int} elements")
    public void addElements(int count) {
        ui.addElements(count);
    }

    @When("I remove one element")
    public void removeOneElement() {
        ui.removeOneElement();
    }

    @Then("there are {int} added elements")
    public void verifyAddedElements(int expected) {
        ui.verifyAddedElements(expected);
    }

    @When("I drag column A onto column B")
    public void dragColumns() {
        ui.dragColumnAOntoColumnB();
    }

    @Then("the first column is {string} and the second column is {string}")
    public void verifyColumns(String first, String second) {
        ui.verifyColumns(first, second);
    }

    @When("I hover over user {int}")
    public void hoverOverUser(int number) {
        ui.hoverOverUser(number);
    }

    @Then("user {int} shows the caption {string}")
    public void verifyUserCaption(int number, String caption) {
        ui.verifyUserCaption(number, caption);
    }

    @Then("table {int} has {int} rows")
    public void verifyTableRows(int table, int rows) {
        ui.verifyTableRowCount(table, rows);
    }

    @Then("table {int} row {int} column {int} is {string}")
    public void verifyTableCell(int table, int row, int column, String expected) {
        ui.verifyTableCell(table, row, column, expected);
    }

    @Then("the {string} column of table {int} contains {string}")
    public void verifyTableColumn(String header, int table, String expected) {
        ui.verifyTableColumnContains(table, header, expected);
    }

    @Then("a picture of table {int} can be taken")
    public void verifyTablePicture(int table) {
        ui.verifyTablePicture(table);
    }

    @Then("the page source mentions {string}")
    public void verifyPageSource(String text) {
        ui.verifyPageSourceMentions(text);
    }

    @When("I resize the browser to {int} by {int}")
    public void resizeBrowser(int width, int height) {
        ui.resizeBrowser(width, height);
    }

    @When("I scroll to the bottom of the page")
    public void scrollToBottom() {
        ui.scrollPageToBottom();
    }

    @When("I scroll to the top of the page")
    public void scrollToTop() {
        ui.scrollPageToTop();
    }

    @Then("the page is scrolled down")
    public void verifyScrolledDown() {
        ui.verifyScrolledDown(true);
    }

    @Then("the page is at the top")
    public void verifyAtTop() {
        ui.verifyScrolledDown(false);
    }

    @Then("the floating menu is still shown")
    public void verifyFloatingMenu() {
        ui.verifyFloatingMenuShown();
    }

    private static List<String> toList(String commaSeparated) {
        return Arrays.stream(commaSeparated.split(",")).map(String::strip).toList();
    }
}
