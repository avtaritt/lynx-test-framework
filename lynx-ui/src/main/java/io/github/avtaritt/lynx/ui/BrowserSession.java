package io.github.avtaritt.lynx.ui;

import io.github.avtaritt.lynx.core.LynxConfig;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;

public class BrowserSession {

    private WebDriver driver;

    public WebDriver getDriver() {
        if (driver == null) {
            driver = createDriver();
        }
        return driver;
    }

    public boolean isStarted() {
        return driver != null;
    }

    public byte[] takeScreenshot() {
        if (driver == null) {
            throw new IllegalStateException("No browser has been started in this scenario");
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public String getCurrentUrl() {
        return driver == null ? "" : driver.getCurrentUrl();
    }

    public void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    static WebDriver createDriver() {
        String browser = LynxConfig.getOrDefault("ui.browser", "chrome").toLowerCase(Locale.ROOT);
        boolean headless = LynxConfig.getBoolean("ui.headless", false);
        Capabilities options = switch (browser) {
            case "chrome", "chromium" -> {
                ChromeOptions chrome = new ChromeOptions();
                if (headless) {
                    chrome.addArguments("--headless=new");
                }
                chrome.addArguments("--disable-dev-shm-usage", "--no-sandbox", "--disable-search-engine-choice-screen");
                yield chrome;
            }
            case "edge" -> {
                EdgeOptions edge = new EdgeOptions();
                if (headless) {
                    edge.addArguments("--headless=new");
                }
                yield edge;
            }
            case "firefox" -> {
                FirefoxOptions firefox = new FirefoxOptions();
                if (headless) {
                    firefox.addArguments("-headless");
                }
                yield firefox;
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported ui.browser '" + browser + "'. Use chrome, firefox or edge.");
        };

        Optional<String> remoteUrl = LynxConfig.getOptional("ui.remoteUrl");
        WebDriver created;
        if (remoteUrl.isPresent()) {
            try {
                created = new RemoteWebDriver(URI.create(remoteUrl.get()).toURL(), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("ui.remoteUrl is not a valid URL: " + remoteUrl.get(), e);
            }
        } else {
            created = switch (options) {
                case ChromeOptions chrome -> new ChromeDriver(chrome);
                case EdgeOptions edge -> new EdgeDriver(edge);
                case FirefoxOptions firefox -> new FirefoxDriver(firefox);
                default -> throw new IllegalStateException("Unexpected options " + options);
            };
        }

        created.manage().timeouts().implicitlyWait(Duration.ofMillis(LynxConfig.getInt("ui.implicitWaitMs", 0)));
        created.manage().timeouts().pageLoadTimeout(Duration.ofMillis(LynxConfig.getInt("ui.pageLoadTimeoutMs", 30_000)));
        if (LynxConfig.getBoolean("ui.maximize", false)) {
            created.manage().window().maximize();
        } else {
            created.manage().window().setSize(new Dimension(
                    LynxConfig.getInt("ui.width", 1366), LynxConfig.getInt("ui.height", 768)));
        }
        return created;
    }
}
