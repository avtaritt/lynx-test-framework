package io.github.avtaritt.lynx.examples.steps;

import io.github.avtaritt.lynx.bdd.TestContext;
import io.github.avtaritt.lynx.core.LynxConfig;
import io.github.avtaritt.lynx.core.TestData;
import io.github.avtaritt.lynx.ui.BasePage;
import io.github.avtaritt.lynx.ui.Locator;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class UiSteps extends BasePage {

    private static final Locator CLOSE_WELCOME_BUTTON = Locator.css("Shop.closeWelcome", "button[aria-label='Close Welcome Banner']");
    private static final Locator ACCEPT_COOKIES_BUTTON = Locator.css("Shop.acceptCookies", "[aria-label='dismiss cookie message']");
    private static final Locator DIALOG_OVERLAY = Locator.css("Shop.overlay", ".cdk-overlay-backdrop");
    private static final Locator OPEN_SEARCH_BUTTON = Locator.css("Shop.openSearch", "#searchQuery button[aria-label='Open search']");
    private static final Locator SEARCH_INPUT = Locator.css("Shop.searchInput", "#searchQuery input");
    private static final Locator SEARCHED_TERM = Locator.id("Shop.searchedTerm", "searchValue");
    private static final Locator ACCOUNT_BUTTON = Locator.id("Shop.accountButton", "navbarAccount");
    private static final Locator ACCOUNT_MENU = Locator.css("Shop.accountMenu", ".mat-mdc-menu-panel");
    private static final Locator PROFILE_OPTION = Locator.css("Shop.profileOption", "button[aria-label='Go to user profile']");
    private static final Locator ACCOUNT_EMAIL = Locator.css("Shop.accountEmail", "button[aria-label='Go to user profile'] span");
    private static final Locator LOGIN_OPTION = Locator.id("Shop.loginOption", "navbarLoginButton");
    private static final Locator LOGOUT_OPTION = Locator.id("Shop.logoutOption", "navbarLogoutButton");
    private static final Locator BASKET_BUTTON = Locator.css("Shop.basketButton", "button[aria-label='Show the shopping cart']");
    private static final Locator BASKET_COUNTER = Locator.css("Shop.basketCounter", "button[aria-label='Show the shopping cart'] .fa-layers-counter");
    private static final Locator HEADING = Locator.css("Shop.heading", "main .heading");
    private static final Locator PRODUCT_CARDS = Locator.css("Shop.productCards", "app-product");
    private static final Locator PRODUCT_NAMES = Locator.css("Shop.productNames", "app-product .info-box .name");
    private static final Locator PRODUCT_PART = Locator.xpath("Shop.product",
            "//app-product[.//div[contains(@class,'name') and normalize-space()=%s]]%s");
    private static final Locator NO_RESULTS_MESSAGE = Locator.css("Shop.noResults", ".emptyState mat-card-title .noResultText");
    private static final Locator HINT = Locator.css("Shop.hint", ".mat-mdc-tooltip");
    private static final Locator PAGE_RANGE = Locator.css("Shop.pageRange", ".mat-mdc-paginator-range-label");
    private static final Locator DETAILS_DIALOG = Locator.css("Shop.detailsDialog", "mat-dialog-container");
    private static final Locator DETAILS_NAME = Locator.css("Shop.detailsName", "mat-dialog-container h1");
    private static final Locator DETAILS_PRICE = Locator.css("Shop.detailsPrice", "mat-dialog-container .item-price");
    private static final Locator CLOSE_DETAILS_BUTTON = Locator.css("Shop.closeDetails", "button[aria-label='Close Dialog']");
    private static final Locator CONFIRMATION = Locator.css("Shop.confirmation", ".mat-mdc-snack-bar-label");
    private static final Locator SHOP_EMAIL_FIELD = Locator.id("ShopLogin.email", "email");
    private static final Locator SHOP_PASSWORD_FIELD = Locator.id("ShopLogin.password", "password");
    private static final Locator SHOP_LOGIN_BUTTON = Locator.id("ShopLogin.loginButton", "loginButton");
    private static final Locator SHOP_LOGIN_ERROR = Locator.css("ShopLogin.error", "p.error");
    private static final Locator BASKET_PRODUCT_NAMES = Locator.css("Basket.productNames", "mat-row .mat-column-product");
    private static final Locator BASKET_TOTAL = Locator.id("Basket.total", "price");

    private static final Locator USERNAME_FIELD = Locator.id("Practice.username", "username");
    private static final Locator PASSWORD_FIELD = Locator.id("Practice.password", "password");
    private static final Locator LOGIN_BUTTON = Locator.css("Practice.loginButton", "#login button[type='submit']");
    private static final Locator FLASH_MESSAGE = Locator.id("Practice.flash", "flash");
    private static final Locator SECURE_USERNAME = Locator.css("Practice.secureUsername", ".example #username");
    private static final Locator KEY_FIELD = Locator.id("Practice.keyField", "target");
    private static final Locator RESULT = Locator.id("Practice.result", "result");
    private static final Locator CHECKBOX = Locator.css("Practice.checkbox", "#checkboxes input:nth-of-type(%s)");
    private static final Locator DROPDOWN = Locator.id("Practice.dropdown", "dropdown");
    private static final Locator MULTI_SELECT = Locator.id("Practice.multiSelect", "multiple-dropdown");
    private static final Locator FRUIT_COMBO = Locator.id("Practice.fruitCombo", "fruit-combo");
    private static final Locator FRUIT_OPTION = Locator.xpath("Practice.fruitOption", "//div[@role='option' and normalize-space()=%s]");
    private static final Locator FILE_INPUT = Locator.id("Practice.fileInput", "file-upload");
    private static final Locator UPLOAD_BUTTON = Locator.id("Practice.uploadButton", "file-submit");
    private static final Locator UPLOADED_FILES = Locator.id("Practice.uploadedFiles", "uploaded-files");
    private static final Locator FRAME_BODY = Locator.tag("Practice.frameBody", "body");
    private static final Locator MIDDLE_FRAME_TEXT = Locator.id("Practice.middleFrameText", "content");
    private static final Locator LEFT_FRAME = Locator.css("Practice.leftFrame", "frame[name='frame-left']");
    private static final Locator INLINE_FRAME = Locator.id("Practice.inlineFrame", "srcdoc-frame");
    private static final Locator INLINE_FRAME_TEXT = Locator.id("Practice.inlineFrameText", "srcdoc-text");
    private static final Locator INLINE_FRAME_INPUT = Locator.id("Practice.inlineFrameInput", "srcdoc-input");
    private static final Locator FRAME_HOST = Locator.id("Practice.frameHost", "frame-host");
    private static final Locator FRAME_TITLE = Locator.id("Practice.frameTitle", "frame-title");
    private static final Locator OUTER_CARD = Locator.id("Practice.outerCard", "outer-card");
    private static final Locator CLOSED_CARD = Locator.id("Practice.closedCard", "closed-card");
    private static final Locator NESTED_RESULT = Locator.id("Practice.nestedResult", "nested-result");
    private static final Locator NEW_TAB_LINK = Locator.linkText("Practice.newTabLink", "Click Here");
    private static final Locator TAB_HEADING = Locator.css("Practice.tabHeading", ".example h3");
    private static final Locator BUTTON_WITH_TEXT = Locator.xpath("Practice.button", "//button[normalize-space()=%s]");
    private static final Locator HOT_SPOT = Locator.id("Practice.hotSpot", "hot-spot");
    private static final Locator ACCEPT_ALL_COOKIES = Locator.id("Practice.acceptAllCookies", "accept-all");
    private static final Locator COOKIE_BANNER = Locator.id("Practice.cookieBanner", "cookie-banner");
    private static final Locator CONSENT_STATUS = Locator.id("Practice.consentStatus", "consent-status");
    private static final Locator START_BUTTON = Locator.css("Practice.startButton", "#start button");
    private static final Locator FINISH_TEXT = Locator.css("Practice.finishText", "#finish h4");
    private static final Locator TEXT_FIELD = Locator.css("Practice.textField", "#input-example input");
    private static final Locator ENABLE_BUTTON = Locator.css("Practice.enableButton", "#input-example button");
    private static final Locator CONTROLS_MESSAGE = Locator.id("Practice.controlsMessage", "message");
    private static final Locator ADD_ELEMENT_BUTTON = Locator.css("Practice.addElement", "button[onclick='addElement()']");
    private static final Locator ADDED_ELEMENTS = Locator.css("Practice.addedElements", ".added-manually");
    private static final Locator COLUMN_A = Locator.id("Practice.columnA", "column-a");
    private static final Locator COLUMN_B = Locator.id("Practice.columnB", "column-b");
    private static final Locator COLUMN_A_HEADER = Locator.css("Practice.columnAHeader", "#column-a header");
    private static final Locator COLUMN_B_HEADER = Locator.css("Practice.columnBHeader", "#column-b header");
    private static final Locator USER_FIGURE = Locator.xpath("Practice.userFigure", "(//div[@class='figure'])[%s]");
    private static final Locator USER_CAPTION = Locator.xpath("Practice.userCaption", "(//div[@class='figure'])[%s]//h5");
    private static final Locator TABLE = Locator.id("Practice.table", "table%s");
    private static final Locator FLOATING_MENU = Locator.id("Practice.floatingMenu", "menu");

    public UiSteps(TestContext context) {
        super(context.getBrowser().getDriver());
    }

    public void openShopPage(String path) {
        openUrl(LynxConfig.get("juiceshop.baseUrl") + "/#" + path);
        closeWelcomeAndAcceptCookies();
    }

    public void openShopHomePage() {
        openShopPage("/");
        waitForVisible(PRODUCT_NAMES);
    }

    public void closeWelcomeAndAcceptCookies() {
        if (clickIfPresent(CLOSE_WELCOME_BUTTON, Duration.ofSeconds(5))) {
            waitForInvisible(DIALOG_OVERLAY);
        }
        clickIfPresent(ACCEPT_COOKIES_BUTTON, Duration.ofSeconds(2));
    }

    public void searchShop(String term) {
        clickIfPresent(OPEN_SEARCH_BUTTON, Duration.ofSeconds(2));
        type(SEARCH_INPUT, term);
        pressKey(SEARCH_INPUT, Keys.ENTER);
        waitForUrlContains("q=");
        waitForText(SEARCHED_TERM, term);
    }

    public void verifySearchHeading(String term) {
        verifyText(SEARCHED_TERM, term);
    }

    public void verifyShownProducts(List<String> expectedNames) {
        assertThat(expectedNames).as("products the API found").isNotEmpty();
        waitForVisible(PRODUCT_NAMES);
        assertThat(getTexts(PRODUCT_NAMES)).containsExactlyInAnyOrderElementsOf(expectedNames);
    }

    public void verifySearchMessage(String message) {
        verifyText(NO_RESULTS_MESSAGE, message);
    }

    public void verifyNoProductsShown() {
        verifyElementCount(PRODUCT_CARDS, 0);
    }

    public void verifyPageHeading(String heading) {
        verifyText(HEADING, heading);
    }

    public void verifyProductShownWithPicture(String productName) {
        verifyText(product(productName, "//div[contains(@class,'name')]"), productName);
        verifyAttribute(product(productName, "//img"), "alt", productName);
    }

    public void hoverOverProduct(String productName) {
        hover(product(productName, "//section"));
    }

    public void verifyHint(String hint) {
        verifyText(HINT, hint);
    }

    public void scrollToPageControls() {
        scrollTo(PAGE_RANGE);
    }

    public void verifyTotalProductCount(int expected) {
        String range = getText(PAGE_RANGE);
        assertThat(Integer.parseInt(range.substring(range.lastIndexOf(' ') + 1))).as("products in the shop").isEqualTo(expected);
    }

    public void openProductDetails(String productName) {
        click(product(productName, "//section"));
        waitForVisible(DETAILS_DIALOG);
    }

    public void verifyProductDetails(String productName, String price) {
        verifyText(DETAILS_NAME, productName);
        assertThat(getText(DETAILS_PRICE).replace("¤", "").strip()).as("price in details").isEqualTo(price);
    }

    public void closeProductDetails() {
        click(CLOSE_DETAILS_BUTTON);
        waitForInvisible(DETAILS_DIALOG);
    }

    public void verifyProductDetailsClosed() {
        verifyNotVisible(DETAILS_DIALOG);
    }

    public void openShopLoginPage() {
        openShopPage("/login");
    }

    public void loginToShop(String email, String password) {
        type(SHOP_EMAIL_FIELD, email);
        type(SHOP_PASSWORD_FIELD, password);
        click(SHOP_LOGIN_BUTTON);
    }

    public void loginToShopAndWait(String email, String password) {
        openShopLoginPage();
        loginToShop(email, password);
        waitForUrlContains("/search");
    }

    public void verifyShopLoginError(String message) {
        verifyText(SHOP_LOGIN_ERROR, message);
    }

    public void verifyStillOnShopLoginPage() {
        assertThat(getCurrentUrl()).endsWith("/#/login");
    }

    public void verifyShopPasswordHidden() {
        verifyAttribute(SHOP_PASSWORD_FIELD, "type", "password");
    }

    public void verifyLoggedInAs(String email) {
        verifyNotVisible(SHOP_LOGIN_ERROR);
        click(ACCOUNT_BUTTON);
        verifyText(ACCOUNT_EMAIL, email);
        pressKey(PROFILE_OPTION, Keys.ESCAPE);
        waitForInvisible(ACCOUNT_MENU);
    }

    public void logoutOfShop() {
        click(ACCOUNT_BUTTON);
        click(LOGOUT_OPTION);
        waitForInvisible(ACCOUNT_MENU);
    }

    public void verifyLoginOptionOffered() {
        click(ACCOUNT_BUTTON);
        verifyVisible(LOGIN_OPTION);
    }

    public String addToBasket(String productName) {
        click(product(productName, "//button[contains(@class,'btn-basket')]"));
        waitForTextContains(CONFIRMATION, "basket");
        return getText(CONFIRMATION);
    }

    public void verifyBasketCounter(int expected) {
        verifyText(BASKET_COUNTER, String.valueOf(expected));
    }

    public void openBasket() {
        click(BASKET_BUTTON);
        waitForUrlContains("/basket");
    }

    public void verifyBasketContainsOnly(String productName) {
        waitForVisible(BASKET_PRODUCT_NAMES);
        assertThat(getTexts(BASKET_PRODUCT_NAMES)).containsExactly(productName);
    }

    public void verifyBasketTotal(String total) {
        String text = getText(BASKET_TOTAL);
        assertThat(text.substring(text.indexOf(':') + 1).replace("¤", "").strip()).as("basket total").isEqualTo(total);
    }

    public void openPracticePage(String path) {
        openUrl(practiceUrl(path));
    }

    public void typeUsername(String username, String how) {
        switch (how) {
            case "normally" -> type(USERNAME_FIELD, username);
            case "slowly" -> typeSlowly(USERNAME_FIELD, username, Duration.ofMillis(50));
            case "with keyboard actions" -> typeWithActions(USERNAME_FIELD, username);
            case "with JavaScript" -> typeWithJavaScript(USERNAME_FIELD, username);
            case "in two parts" -> {
                int middle = username.length() / 2;
                type(USERNAME_FIELD, username.substring(0, middle));
                appendText(USERNAME_FIELD, username.substring(middle));
            }
            default -> throw new IllegalArgumentException("Unknown way of typing: " + how);
        }
        verifyValue(USERNAME_FIELD, username);
    }

    public void typePassword(String password) {
        type(PASSWORD_FIELD, password);
    }

    public void pressLoginButton() {
        click(LOGIN_BUTTON);
        waitForPageLoad();
    }

    public void verifyFlashMessage(String message) {
        verifyTextContains(FLASH_MESSAGE, message);
    }

    public void verifySecureAreaUser(String username) {
        verifyUrlContains("/secure");
        verifyText(SECURE_USERNAME, username);
    }

    public void clearUsernameWithKeyboard() {
        clearField(USERNAME_FIELD);
    }

    public void verifyUsernameValue(String expected) {
        verifyValue(USERNAME_FIELD, expected);
    }

    public void verifyPasswordValue(String expected) {
        verifyValue(PASSWORD_FIELD, expected);
    }

    public void copyUsernameIntoPassword() {
        copyAndPaste(USERNAME_FIELD, PASSWORD_FIELD);
    }

    public void pasteIntoUsername(String text) {
        pasteText(USERNAME_FIELD, text);
    }

    public void pressKeyInKeyField(String keyName) {
        pressKey(KEY_FIELD, Keys.valueOf(keyName));
    }

    public void pressKeyOnPage(String keyName) {
        pressKeys(Keys.valueOf(keyName));
    }

    public void verifyResult(String expected) {
        verifyText(RESULT, expected);
    }

    public void tickCheckbox(int number) {
        check(CHECKBOX.with(number));
    }

    public void clearCheckbox(int number) {
        uncheck(CHECKBOX.with(number));
    }

    public void verifyCheckbox(int number, boolean ticked) {
        if (ticked) {
            verifySelected(CHECKBOX.with(number));
        } else {
            verifyNotSelected(CHECKBOX.with(number));
        }
    }

    public void verifyDropdownOptions(List<String> expected) {
        assertThat(getDropdownOptions(DROPDOWN)).containsExactlyElementsOf(expected);
    }

    public void chooseFromDropdownByText(String text) {
        selectByText(DROPDOWN, text);
    }

    public void chooseFromDropdownByValue(String value) {
        selectByValue(DROPDOWN, value);
    }

    public void chooseFromDropdownByPosition(int index) {
        selectByIndex(DROPDOWN, index);
    }

    public void verifyDropdownShows(String expected) {
        assertThat(getSelectedText(DROPDOWN)).isEqualTo(expected);
    }

    public void chooseFromMultiSelect(List<String> options) {
        options.forEach(option -> selectByText(MULTI_SELECT, option));
    }

    public void clearMultiSelect() {
        deselectAll(MULTI_SELECT);
    }

    public void verifyMultiSelectShows(List<String> expected) {
        assertThat(getSelectedTexts(MULTI_SELECT)).containsExactlyElementsOf(expected);
    }

    public void chooseFruit(String fruit) {
        selectFromCustomDropdown(FRUIT_COMBO, FRUIT_OPTION.with(fruit));
        waitForAttribute(FRUIT_COMBO, "aria-expanded", "false");
    }

    public void uploadNewFile(String fileName) {
        uploadFile(FILE_INPUT, TestData.createTempFile(fileName, "Uploaded by Lynx"));
        click(UPLOAD_BUTTON);
    }

    public void verifyUploadedFile(String fileName) {
        verifyText(UPLOADED_FILES, fileName);
    }

    public String readMiddleFrame() {
        switchToMainPage();
        switchToFrame("frame-top");
        switchToFrame("frame-middle");
        return getText(MIDDLE_FRAME_TEXT);
    }

    public String readLeftFrame() {
        switchToMainPage();
        switchToFrame("frame-top");
        switchToFrame("frame-middle");
        switchToParentFrame();
        switchToFrame(LEFT_FRAME);
        return getText(FRAME_BODY);
    }

    public String readBottomFrame() {
        switchToMainPage();
        switchToFrame(1);
        String text = getText(FRAME_BODY);
        switchToMainPage();
        return text;
    }

    public void typeIntoInlineFrame(String text) {
        switchToFrame(INLINE_FRAME);
        type(INLINE_FRAME_INPUT, text);
        switchToMainPage();
    }

    public void verifyInlineFrame(String expectedText, String expectedValue) {
        switchToFrame(INLINE_FRAME);
        verifyText(INLINE_FRAME_TEXT, expectedText);
        verifyValue(INLINE_FRAME_INPUT, expectedValue);
        switchToMainPage();
    }

    public void verifyFrameInShadowRoot(String expected) {
        switchToFrameInShadowRoot(FRAME_HOST, "#shadow-frame");
        verifyText(FRAME_TITLE, expected);
        switchToMainPage();
    }

    public void clickButtonInNestedShadowRoots() {
        clickInShadowRoot(OUTER_CARD, "#inner-card", "#inner-button");
    }

    public void verifyShadowResult(String expected) {
        verifyText(NESTED_RESULT, expected);
    }

    public void verifyClosedShadowText(String expected) {
        assertThat(getTextInShadowRoot(CLOSED_CARD, "#closed-text")).isEqualTo(expected);
    }

    public void typeIntoClosedShadowRoot(String text) {
        typeInShadowRoot(CLOSED_CARD, text, "#closed-input");
    }

    public void verifyClosedShadowInput(String expected) {
        assertThat(findInShadowRoot(CLOSED_CARD, "#closed-input").getDomProperty("value")).isEqualTo(expected);
    }

    public void clickNewTabLink() {
        click(NEW_TAB_LINK);
        waitForTabCount(2);
    }

    public void verifyTabCount(int expected) {
        assertThat(getTabCount()).as("open tabs").isEqualTo(expected);
    }

    public void switchToTabTitled(String title) {
        switchToTabWithTitle(title);
        waitForTitle(title);
    }

    public void verifyTabHeading(String expected) {
        verifyText(TAB_HEADING, expected);
    }

    public void closeTab() {
        closeCurrentTab();
    }

    public void openPracticePageInNewTab(String path) {
        openNewTab(practiceUrl(path));
    }

    public void goToNewestTab() {
        switchToNewestTab();
    }

    public void goToMainTab() {
        switchToMainTab();
    }

    public void clickButton(String text) {
        click(BUTTON_WITH_TEXT.with(text));
    }

    public String readAndAcceptAlert() {
        return acceptAlert();
    }

    public String readAndDismissAlert() {
        return dismissAlert();
    }

    public void answerPrompt(String answer) {
        typeIntoAlert(answer);
    }

    public String readAlertWithoutClosing() {
        return getAlertText();
    }

    public void rightClickHotSpot() {
        rightClick(HOT_SPOT);
    }

    public void acceptAllCookies() {
        click(ACCEPT_ALL_COOKIES);
        waitForPageLoad();
    }

    public void verifyConsentStatus(String expected) {
        verifyText(CONSENT_STATUS, expected);
    }

    public void verifyBrowserCookie(String name, String expected) {
        assertThat(getCookieValue(name)).as("cookie %s", name).isEqualTo(expected);
    }

    public void setBrowserCookie(String name, String value) {
        addCookie(name, value);
    }

    public void removeBrowserCookie(String name) {
        deleteCookie(name);
    }

    public void removeAllBrowserCookies() {
        deleteAllCookies();
    }

    public void verifyCookieBanner(boolean shown) {
        if (shown) {
            verifyVisible(COOKIE_BANNER);
        } else {
            verifyNotVisible(COOKIE_BANNER);
        }
    }

    public void pressStart() {
        click(START_BUTTON);
    }

    public void verifyFinishAfterExplicitWait(String expected) {
        assertThat(waitForVisible(FINISH_TEXT).getText()).isEqualTo(expected);
    }

    public void verifyFinishAfterFluentWait(String expected) {
        assertThat(fluentWaitForVisible(FINISH_TEXT, Duration.ofSeconds(15), Duration.ofMillis(250)).getText())
                .isEqualTo(expected);
    }

    public void verifyFinishAfterImplicitWait(String expected) {
        setImplicitWait(Duration.ofSeconds(15));
        try {
            assertThat(isPresent(FINISH_TEXT)).as("finish text exists").isTrue();
        } finally {
            clearImplicitWait();
        }
        verifyText(FINISH_TEXT, expected);
    }

    public void verifyTextFieldEnabled(boolean enabled) {
        if (enabled) {
            verifyEnabled(TEXT_FIELD);
        } else {
            verifyDisabled(TEXT_FIELD);
        }
    }

    public void enableTextField() {
        click(ENABLE_BUTTON);
        waitForClickable(TEXT_FIELD);
        waitForTextContains(CONTROLS_MESSAGE, "enabled");
    }

    public void verifyControlsMessage(String expected) {
        verifyText(CONTROLS_MESSAGE, expected);
    }

    public void typeIntoTextField(String text) {
        type(TEXT_FIELD, text);
    }

    public void verifyTextFieldValue(String expected) {
        verifyValue(TEXT_FIELD, expected);
    }

    public void addElements(int count) {
        clickWithJavaScript(ADD_ELEMENT_BUTTON);
        for (int i = 1; i < count; i++) {
            click(ADD_ELEMENT_BUTTON);
        }
        waitForElementCount(ADDED_ELEMENTS, count);
    }

    public void removeOneElement() {
        int before = countElements(ADDED_ELEMENTS);
        click(ADDED_ELEMENTS);
        waitForElementCount(ADDED_ELEMENTS, before - 1);
    }

    public void verifyAddedElements(int expected) {
        verifyElementCount(ADDED_ELEMENTS, expected);
    }

    public void dragColumnAOntoColumnB() {
        dragAndDropWithJavaScript(COLUMN_A, COLUMN_B);
    }

    public void verifyColumns(String first, String second) {
        verifyText(COLUMN_A_HEADER, first);
        verifyText(COLUMN_B_HEADER, second);
    }

    public void hoverOverUser(int number) {
        hover(USER_FIGURE.with(number));
    }

    public void verifyUserCaption(int number, String expected) {
        verifyVisible(USER_CAPTION.with(number));
        verifyText(USER_CAPTION.with(number), expected);
        assertThat(getCssValue(USER_CAPTION.with(number), "display")).isEqualTo("block");
    }

    public void verifyTableRowCount(int table, int expected) {
        assertThat(getTableRowCount(TABLE.with(table))).isEqualTo(expected);
    }

    public void verifyTableCell(int table, int row, int column, String expected) {
        assertThat(getTableCell(TABLE.with(table), row, column)).isEqualTo(expected);
    }

    public void verifyTableColumnContains(int table, String header, String expected) {
        assertThat(getTableColumn(TABLE.with(table), header)).contains(expected);
    }

    public void verifyTablePicture(int table) {
        byte[] picture = takeElementScreenshot(TABLE.with(table));
        assertThat(picture).as("PNG picture of the table").startsWith((byte) 0x89, (byte) 'P', (byte) 'N', (byte) 'G');
    }

    public void verifyPageSourceMentions(String text) {
        assertThat(getPageSource()).contains(text);
    }

    public void resizeBrowser(int width, int height) {
        setWindowSize(width, height);
    }

    public void scrollPageToBottom() {
        scrollToBottom();
    }

    public void scrollPageToTop() {
        scrollToTop();
    }

    public void verifyScrolledDown(boolean down) {
        long position = ((Number) executeScript("return window.scrollY;")).longValue();
        if (down) {
            assertThat(position).as("scroll position").isPositive();
        } else {
            assertThat(position).as("scroll position").isZero();
        }
    }

    public void verifyFloatingMenuShown() {
        verifyVisible(FLOATING_MENU);
    }

    private static Locator product(String name, String part) {
        return new Locator("Shop.product(" + name + ")" + part, Locator.Type.XPATH,
                PRODUCT_PART.value().formatted(Locator.xpathLiteral(name), part));
    }

    private static String practiceUrl(String path) {
        return LynxConfig.get("practice.baseUrl") + path;
    }
}
