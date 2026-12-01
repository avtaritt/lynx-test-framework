package io.github.avtaritt.lynx.ui;

import io.github.avtaritt.lynx.core.LynxConfig;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.assertj.core.api.SoftAssertions;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class BasePage {

    private static final String DRAG_AND_DROP_SCRIPT = """
            const source = arguments[0], target = arguments[1], data = new DataTransfer();
            const fire = (element, type) => element.dispatchEvent(
                new DragEvent(type, {bubbles: true, cancelable: true, dataTransfer: data}));
            fire(source, 'dragstart'); fire(target, 'dragenter'); fire(target, 'dragover');
            fire(target, 'drop'); fire(source, 'dragend');
            """;
    private static final String SET_VALUE_SCRIPT = """
            const field = arguments[0];
            field.value = arguments[1];
            field.dispatchEvent(new Event('input', {bubbles: true}));
            field.dispatchEvent(new Event('change', {bubbles: true}));
            """;

    private enum Need { VISIBLE, CLICKABLE, PRESENT }

    protected final WebDriver driver;
    private final Duration timeout;

    protected BasePage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.timeout = Duration.ofMillis(LynxConfig.getInt("ui.timeoutMs", 10_000));
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageSource() {
        return driver.getPageSource();
    }

    public void refresh() {
        driver.navigate().refresh();
    }

    public void goBack() {
        driver.navigate().back();
    }

    public void goForward() {
        driver.navigate().forward();
    }

    protected void openUrl(String url) {
        driver.get(url);
    }

    protected void setWindowSize(int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    protected void maximizeWindow() {
        driver.manage().window().maximize();
    }

    protected WebElement waitForVisible(Locator locator) {
        return waitFor(ExpectedConditions.visibilityOfElementLocated(locator.by()), locator + " to be visible");
    }

    protected void waitForInvisible(Locator locator) {
        waitFor(ExpectedConditions.invisibilityOfElementLocated(locator.by()), locator + " to disappear");
    }

    protected WebElement waitForClickable(Locator locator) {
        return waitFor(ExpectedConditions.elementToBeClickable(locator.by()), locator + " to be clickable");
    }

    protected WebElement waitForPresent(Locator locator) {
        return waitFor(ExpectedConditions.presenceOfElementLocated(locator.by()), locator + " to exist");
    }

    protected String waitForText(Locator locator, String expectedText) {
        try {
            waitUpTo(timeout).until(ExpectedConditions.textToBe(locator.by(), expectedText));
            return expectedText;
        } catch (TimeoutException tookTooLong) {
            return getText(locator);
        }
    }

    protected void waitForTextContains(Locator locator, String expectedPart) {
        waitFor(ExpectedConditions.textToBePresentInElementLocated(locator.by(), expectedPart),
                locator + " to contain '" + expectedPart + "'");
    }

    protected void waitForAttribute(Locator locator, String attributeName, String expectedValue) {
        waitFor(ExpectedConditions.attributeToBe(locator.by(), attributeName, expectedValue),
                locator + " to have " + attributeName + "='" + expectedValue + "'");
    }

    protected void waitForUrlContains(String text) {
        waitFor(ExpectedConditions.urlContains(text), "the address to contain '" + text + "'");
    }

    protected void waitForTitle(String expectedTitle) {
        waitFor(ExpectedConditions.titleIs(expectedTitle), "the title to be '" + expectedTitle + "'");
    }

    protected void waitForElementCount(Locator locator, int expectedCount) {
        waitFor(ExpectedConditions.numberOfElementsToBe(locator.by(), expectedCount),
                expectedCount + " elements matching " + locator);
    }

    protected void waitForTabCount(int expectedCount) {
        waitFor(ExpectedConditions.numberOfWindowsToBe(expectedCount), expectedCount + " open tabs");
    }

    protected void waitForPageLoad() {
        waitFor(page -> "complete".equals(((JavascriptExecutor) page).executeScript("return document.readyState")),
                "the page to finish loading");
    }

    protected <T> T waitFluently(Duration maxWait, Duration pollEvery, Function<WebDriver, T> condition) {
        return new FluentWait<>(driver)
                .withTimeout(maxWait)
                .pollingEvery(pollEvery)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .withMessage("condition was not met within " + maxWait.toSeconds() + "s")
                .until(condition);
    }

    protected WebElement fluentWaitForVisible(Locator locator, Duration maxWait, Duration pollEvery) {
        return waitFluently(maxWait, pollEvery, page -> {
            WebElement element = page.findElement(locator.by());
            return element.isDisplayed() ? element : null;
        });
    }

    protected void setImplicitWait(Duration wait) {
        driver.manage().timeouts().implicitlyWait(wait);
    }

    protected void clearImplicitWait() {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    }

    protected void pause(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected void click(Locator locator) {
        waitUpTo(timeout).ignoring(ElementClickInterceptedException.class).until(ignored -> {
            forAction(locator, Need.CLICKABLE).click();
            return true;
        });
    }

    protected boolean clickIfPresent(Locator locator, Duration waitTime) {
        try {
            waitUpTo(waitTime).until(ExpectedConditions.elementToBeClickable(locator.by())).click();
            return true;
        } catch (TimeoutException notPresent) {
            return false;
        }
    }

    protected void clickWithJavaScript(Locator locator) {
        executeScript("arguments[0].click();", forAction(locator, Need.PRESENT));
    }

    protected void doubleClick(Locator locator) {
        new Actions(driver).doubleClick(forAction(locator, Need.CLICKABLE)).perform();
    }

    protected void rightClick(Locator locator) {
        new Actions(driver).contextClick(forAction(locator, Need.VISIBLE)).perform();
    }

    protected void hover(Locator locator) {
        new Actions(driver).moveToElement(forAction(locator, Need.VISIBLE)).perform();
    }

    protected void dragAndDrop(Locator source, Locator target) {
        new Actions(driver).dragAndDrop(forAction(source, Need.VISIBLE), forAction(target, Need.VISIBLE)).perform();
    }

    protected void dragAndDropWithJavaScript(Locator source, Locator target) {
        executeScript(DRAG_AND_DROP_SCRIPT, forAction(source, Need.VISIBLE), forAction(target, Need.VISIBLE));
    }

    protected void scrollTo(Locator locator) {
        executeScript("arguments[0].scrollIntoView({block: 'center'});", waitForPresent(locator));
    }

    protected void scrollToTop() {
        executeScript("window.scrollTo(0, 0);");
    }

    protected void scrollToBottom() {
        executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    protected void check(Locator locator) {
        if (!forAction(locator, Need.CLICKABLE).isSelected()) {
            click(locator);
        }
    }

    protected void uncheck(Locator locator) {
        if (forAction(locator, Need.CLICKABLE).isSelected()) {
            click(locator);
        }
    }

    protected void uploadFile(Locator fileInput, Path file) {
        if (driver.getClass() == RemoteWebDriver.class) {
            ((RemoteWebDriver) driver).setFileDetector(new LocalFileDetector());
        }
        forAction(fileInput, Need.PRESENT).sendKeys(file.toAbsolutePath().toString());
    }

    protected void type(Locator locator, String text) {
        WebElement field = forAction(locator, Need.VISIBLE);
        field.clear();
        field.sendKeys(text);
    }

    protected void appendText(Locator locator, String text) {
        forAction(locator, Need.VISIBLE).sendKeys(text);
    }

    protected void typeSlowly(Locator locator, String text, Duration delayPerKey) {
        WebElement field = forAction(locator, Need.VISIBLE);
        field.clear();
        for (char key : text.toCharArray()) {
            field.sendKeys(String.valueOf(key));
            pause(delayPerKey);
        }
    }

    protected void typeWithActions(Locator locator, String text) {
        WebElement field = forAction(locator, Need.VISIBLE);
        field.clear();
        new Actions(driver).click(field).sendKeys(text).perform();
    }

    protected void typeWithJavaScript(Locator locator, String text) {
        executeScript(SET_VALUE_SCRIPT, forAction(locator, Need.PRESENT), text);
    }

    protected void pasteText(Locator locator, String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        WebElement field = forAction(locator, Need.VISIBLE);
        field.clear();
        field.sendKeys(Keys.chord(shortcutKey(), "v"));
    }

    protected void copyAndPaste(Locator from, Locator to) {
        forAction(from, Need.VISIBLE).sendKeys(Keys.chord(shortcutKey(), "a"), Keys.chord(shortcutKey(), "c"));
        WebElement target = forAction(to, Need.VISIBLE);
        target.clear();
        target.sendKeys(Keys.chord(shortcutKey(), "v"));
    }

    protected void clearField(Locator locator) {
        forAction(locator, Need.VISIBLE).sendKeys(Keys.chord(shortcutKey(), "a"), Keys.DELETE);
    }

    protected void pressKey(Locator locator, Keys key) {
        forAction(locator, Need.VISIBLE).sendKeys(key);
    }

    protected void pressKeys(CharSequence... keys) {
        new Actions(driver).sendKeys(keys).perform();
    }

    protected String getText(Locator locator) {
        return waitForVisible(locator).getText().strip();
    }

    protected List<String> getTexts(Locator locator) {
        return driver.findElements(locator.by()).stream().map(element -> element.getText().strip()).toList();
    }

    protected String getValue(Locator locator) {
        return waitForPresent(locator).getDomProperty("value");
    }

    protected String getAttribute(Locator locator, String attributeName) {
        return waitForPresent(locator).getDomAttribute(attributeName);
    }

    protected String getCssValue(Locator locator, String property) {
        return waitForPresent(locator).getCssValue(property);
    }

    protected int countElements(Locator locator) {
        return driver.findElements(locator.by()).size();
    }

    protected boolean isVisible(Locator locator, Duration waitTime) {
        try {
            waitUpTo(waitTime).until(ExpectedConditions.visibilityOfElementLocated(locator.by()));
            return true;
        } catch (TimeoutException notVisible) {
            return false;
        }
    }

    protected boolean isPresent(Locator locator) {
        return !driver.findElements(locator.by()).isEmpty();
    }

    protected boolean isEnabled(Locator locator) {
        return waitForPresent(locator).isEnabled();
    }

    protected boolean isSelected(Locator locator) {
        return waitForPresent(locator).isSelected();
    }

    protected byte[] takeElementScreenshot(Locator locator) {
        return waitForVisible(locator).getScreenshotAs(OutputType.BYTES);
    }

    protected Object executeScript(String script, Object... arguments) {
        return ((JavascriptExecutor) driver).executeScript(script, arguments);
    }

    protected void selectByText(Locator dropdown, String visibleText) {
        actionDropdown(dropdown).selectByVisibleText(visibleText);
    }

    protected void selectByValue(Locator dropdown, String value) {
        actionDropdown(dropdown).selectByValue(value);
    }

    protected void selectByIndex(Locator dropdown, int index) {
        actionDropdown(dropdown).selectByIndex(index);
    }

    protected void deselectAll(Locator dropdown) {
        actionDropdown(dropdown).deselectAll();
    }

    protected String getSelectedText(Locator dropdown) {
        return dropdown(dropdown).getFirstSelectedOption().getText().strip();
    }

    protected List<String> getSelectedTexts(Locator dropdown) {
        return dropdown(dropdown).getAllSelectedOptions().stream().map(option -> option.getText().strip()).toList();
    }

    protected List<String> getDropdownOptions(Locator dropdown) {
        return dropdown(dropdown).getOptions().stream().map(option -> option.getText().strip()).toList();
    }

    protected void selectFromCustomDropdown(Locator opener, Locator option) {
        click(opener);
        click(option);
    }

    protected void switchToFrame(Locator frame) {
        waitFor(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frame.by()), frame + " to be available");
    }

    protected void switchToFrame(String nameOrId) {
        waitFor(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOrId), "frame '" + nameOrId + "'");
    }

    protected void switchToFrame(int index) {
        waitFor(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index), "frame number " + index);
    }

    protected void switchToFrameInShadowRoot(Locator host, String... cssPath) {
        driver.switchTo().frame(findInShadowRoot(host, cssPath));
    }

    protected void switchToParentFrame() {
        driver.switchTo().parentFrame();
    }

    protected void switchToMainPage() {
        driver.switchTo().defaultContent();
    }

    protected WebElement findInShadowRoot(Locator host, String... cssPath) {
        if (cssPath.length == 0) {
            throw new IllegalArgumentException("Give at least one CSS selector inside the shadow root of " + host);
        }
        SearchContext root = waitForPresent(host).getShadowRoot();
        WebElement element = null;
        for (int i = 0; i < cssPath.length; i++) {
            element = root.findElement(By.cssSelector(cssPath[i]));
            if (i < cssPath.length - 1) {
                root = element.getShadowRoot();
            }
        }
        return element;
    }

    protected String getTextInShadowRoot(Locator host, String... cssPath) {
        return findInShadowRoot(host, cssPath).getText().strip();
    }

    protected void clickInShadowRoot(Locator host, String... cssPath) {
        findInShadowRoot(host, cssPath).click();
    }

    protected void typeInShadowRoot(Locator host, String text, String... cssPath) {
        WebElement field = findInShadowRoot(host, cssPath);
        try {
            field.clear();
            field.sendKeys(text);
        } catch (ElementNotInteractableException closedShadowRoot) {
            executeScript(SET_VALUE_SCRIPT, field, text);
        }
    }

    protected void openNewTab(String url) {
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(url);
    }

    protected void switchToTab(int index) {
        List<String> tabs = new ArrayList<>(driver.getWindowHandles());
        if (index < 0 || index >= tabs.size()) {
            throw new IllegalArgumentException("There is no tab " + index + "; " + tabs.size() + " tabs are open");
        }
        driver.switchTo().window(tabs.get(index));
    }

    protected void switchToNewestTab() {
        switchToTab(getTabCount() - 1);
    }

    protected void switchToMainTab() {
        switchToTab(0);
    }

    protected void switchToTabWithTitle(String title) {
        for (String tab : driver.getWindowHandles()) {
            if (title.equals(driver.switchTo().window(tab).getTitle())) {
                return;
            }
        }
        throw new NoSuchElementException("No open tab has the title '" + title + "'");
    }

    protected void closeCurrentTab() {
        driver.close();
        switchToMainTab();
    }

    protected int getTabCount() {
        return driver.getWindowHandles().size();
    }

    protected String acceptAlert() {
        Alert alert = waitForAlert();
        String text = alert.getText();
        alert.accept();
        return text;
    }

    protected String dismissAlert() {
        Alert alert = waitForAlert();
        String text = alert.getText();
        alert.dismiss();
        return text;
    }

    protected String getAlertText() {
        return waitForAlert().getText();
    }

    protected void typeIntoAlert(String text) {
        Alert alert = waitForAlert();
        alert.sendKeys(text);
        alert.accept();
    }

    protected void addCookie(String name, String value) {
        driver.manage().addCookie(new Cookie(name, value));
    }

    protected String getCookieValue(String name) {
        Cookie cookie = driver.manage().getCookieNamed(name);
        return cookie == null ? null : cookie.getValue();
    }

    protected void deleteCookie(String name) {
        driver.manage().deleteCookieNamed(name);
    }

    protected void deleteAllCookies() {
        driver.manage().deleteAllCookies();
    }

    protected int getTableRowCount(Locator table) {
        return tableRows(table).size();
    }

    protected String getTableCell(Locator table, int row, int column) {
        List<WebElement> rows = tableRows(table);
        if (row < 1 || row > rows.size()) {
            throw new IllegalArgumentException(table + " has no row " + row + "; it has " + rows.size());
        }
        return rows.get(row - 1).findElements(By.cssSelector("td")).get(column - 1).getText().strip();
    }

    protected List<String> getTableColumn(Locator table, String header) {
        List<String> headers = waitForVisible(table).findElements(By.cssSelector("thead th")).stream()
                .map(cell -> cell.getText().strip()).toList();
        int index = headers.indexOf(header);
        if (index < 0) {
            throw new IllegalArgumentException(table + " has no column '" + header + "'. Columns: " + headers);
        }
        return tableRows(table).stream()
                .map(row -> row.findElements(By.cssSelector("td")).get(index).getText().strip())
                .toList();
    }

    protected void verifyText(Locator locator, String expected) {
        assertThat(waitForText(locator, expected)).as("text of %s", locator).isEqualTo(expected);
    }

    protected void verifyTexts(Map<Locator, String> expected) {
        SoftAssertions softly = new SoftAssertions();
        expected.forEach((locator, text) ->
                softly.assertThat(waitForText(locator, text)).as("text of %s", locator).isEqualTo(text));
        softly.assertAll();
    }

    protected void verifyTextContains(Locator locator, String expectedPart) {
        assertThat(getText(locator)).as("text of %s", locator).contains(expectedPart);
    }

    protected void verifyVisible(Locator locator) {
        assertThat(isVisible(locator, timeout)).as("%s is visible", locator).isTrue();
    }

    protected void verifyNotVisible(Locator locator) {
        assertThat(isVisible(locator, Duration.ZERO)).as("%s is visible", locator).isFalse();
    }

    protected void verifyEnabled(Locator locator) {
        assertThat(isEnabled(locator)).as("%s is enabled", locator).isTrue();
    }

    protected void verifyDisabled(Locator locator) {
        assertThat(isEnabled(locator)).as("%s is enabled", locator).isFalse();
    }

    protected void verifySelected(Locator locator) {
        assertThat(isSelected(locator)).as("%s is selected", locator).isTrue();
    }

    protected void verifyNotSelected(Locator locator) {
        assertThat(isSelected(locator)).as("%s is selected", locator).isFalse();
    }

    protected void verifyValue(Locator locator, String expected) {
        assertThat(getValue(locator)).as("value of %s", locator).isEqualTo(expected);
    }

    protected void verifyAttribute(Locator locator, String attributeName, String expected) {
        assertThat(getAttribute(locator, attributeName)).as("%s of %s", attributeName, locator).isEqualTo(expected);
    }

    protected void verifyElementCount(Locator locator, int expected) {
        assertThat(countElements(locator)).as("number of %s", locator).isEqualTo(expected);
    }

    protected void verifyTitle(String expected) {
        assertThat(getTitle()).as("page title").isEqualTo(expected);
    }

    protected void verifyUrlContains(String expectedPart) {
        assertThat(getCurrentUrl()).as("page address").contains(expectedPart);
    }

    private Select dropdown(Locator locator) {
        return new Select(waitForVisible(locator));
    }

    private Select actionDropdown(Locator locator) {
        return new Select(forAction(locator, Need.VISIBLE));
    }

    private WebElement forAction(Locator locator, Need need) {
        HealingMode mode = HealingMode.current();
        if (mode == HealingMode.OFF) {
            return find(locator, need);
        }
        Optional<HealEvent> healedBefore = SelfHealing.known(locator);
        if (healedBefore.isPresent() && driver.findElements(locator.by()).isEmpty()) {
            HealEvent repeat = healedBefore.get();
            HealEvent event = new HealEvent(repeat.locatorName(), repeat.original(), repeat.suggested(),
                    repeat.score(), repeat.runnerUp(), mode, getCurrentUrl());
            return useHealed(event, need);
        }
        try {
            WebElement element = find(locator, need);
            SelfHealing.capture(driver, locator, element);
            return element;
        } catch (TimeoutException notFound) {
            if (!driver.findElements(locator.by()).isEmpty()) {
                throw notFound;
            }
            SelfHealing.Search search = SelfHealing.search(driver, locator);
            if (search.match().isEmpty()) {
                notFound.addSuppressed(new IllegalStateException("Self-healing did not step in: " + search.reason()));
                throw notFound;
            }
            HealEvent event = SelfHealing.record(driver, locator, search.match().get(), search.runnerUp(), mode);
            if (mode == HealingMode.FAIL) {
                throw new LocatorHealedException(event);
            }
            return find(SelfHealing.toLocator(locator.name(), event.suggested()), need);
        }
    }

    private WebElement useHealed(HealEvent event, Need need) {
        SelfHealing.report(event);
        if (event.mode() == HealingMode.FAIL) {
            throw new LocatorHealedException(event);
        }
        return find(SelfHealing.toLocator(event.locatorName(), event.suggested()), need);
    }

    private WebElement find(Locator locator, Need need) {
        return switch (need) {
            case VISIBLE -> waitForVisible(locator);
            case CLICKABLE -> waitForClickable(locator);
            case PRESENT -> waitForPresent(locator);
        };
    }

    private List<WebElement> tableRows(Locator table) {
        return waitForVisible(table).findElements(By.cssSelector("tbody tr"));
    }

    private Alert waitForAlert() {
        return waitFor(ExpectedConditions.alertIsPresent(), "an alert");
    }

    private static Keys shortcutKey() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac") ? Keys.COMMAND : Keys.CONTROL;
    }

    private <T> T waitFor(ExpectedCondition<T> condition, String description) {
        try {
            return waitUpTo(timeout).until(condition);
        } catch (TimeoutException e) {
            throw new TimeoutException("Waited " + timeout.toSeconds() + "s for " + description, e);
        }
    }

    private WebDriverWait waitUpTo(Duration waitTime) {
        return new WebDriverWait(driver, waitTime);
    }
}
