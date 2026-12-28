package com.qa.architecture.driver;

import com.qa.architecture.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.Locale;
import java.util.Objects;

/**
 * Thread-safe WebDriver factory using {@link ThreadLocal}.
 *
 * <p>Why {@code ThreadLocal}? During parallel execution, multiple scenarios run at the same time
 * on separate threads. Storing one {@link WebDriver} per thread guarantees scenarios never hijack
 * or quit each other's browser session.
 *
 * <p>Selenium 4 ships with built-in Selenium Manager, so matching browser drivers are resolved
 * automatically without setting {@code webdriver.*.driver} paths or adding WebDriverManager.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
        // Utility class; prevent instantiation.
    }

    public static WebDriver initDriver(String browser, boolean headless) {
        if (DRIVER.get() != null) {
            throw new IllegalStateException("WebDriver is already initialized for thread: " + Thread.currentThread().getName());
        }

        Objects.requireNonNull(browser, "Browser name must not be null");
        // Validate config before launching a browser process to avoid orphaned sessions.
        int pageLoadTimeoutSeconds = ConfigManager.getPageLoadTimeoutSeconds();

        String normalizedBrowser = browser.trim().toLowerCase(Locale.ROOT);
        WebDriver driver = switch (normalizedBrowser) {
            case "chrome" -> createChromeDriver(headless);
            case "edge" -> createEdgeDriver(headless);
            case "firefox" -> createFirefoxDriver(headless);
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Supported values: chrome, edge, firefox."
            );
        };

        try {
            // Best practice: keep implicit wait at ZERO when using explicit WebDriverWait.
            // Mixing implicit and explicit waits causes unpredictable combined timeouts.
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSeconds));

            if (!headless) {
                driver.manage().window().maximize();
            }

            DRIVER.set(driver);
            return driver;
        } catch (RuntimeException ex) {
            driver.quit();
            throw ex;
        }
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver is not initialized for thread: " + Thread.currentThread().getName()
                            + ". Ensure Hooks @Before runs before accessing the driver."
            );
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            // Always remove ThreadLocal reference to avoid memory leaks on pooled threads.
            DRIVER.remove();
        }
    }

    private static WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--disable-gpu");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--disable-gpu");
        }
        return new EdgeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return new FirefoxDriver(options);
    }
}
