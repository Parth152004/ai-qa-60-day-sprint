package com.qa.architecture.hooks;

import com.qa.architecture.config.ConfigManager;
import com.qa.architecture.context.TestContext;
import com.qa.architecture.driver.DriverFactory;
import com.qa.architecture.support.LocalDemoApp;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cucumber lifecycle hooks for browser setup, failure screenshot capture, and cleanup.
 *
 * <p>Hook ordering reminder for interviews:
 * <ul>
 *   <li>{@code @Before(order = 0)} executes before {@code @Before(order = 1)} (ascending).</li>
 *   <li>{@code @After(order = 1)} executes before {@code @After(order = 0)} (descending).</li>
 * </ul>
 */
public class Hooks {

    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void setUp(Scenario scenario) {
        String baseUrl = ConfigManager.usesLocalDemoApp()
                ? LocalDemoApp.getBaseUrl()
                : ConfigManager.getBaseUrl();
        context.setBaseUrl(baseUrl);

        String browser = ConfigManager.getBrowser();
        boolean headless = ConfigManager.isHeadless();
        LOG.info("[{}] Starting scenario '{}' | browser={} | headless={} | baseUrl={}",
                Thread.currentThread().getName(), scenario.getName(), browser, headless, baseUrl);

        DriverFactory.initDriver(browser, headless);
    }

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverFactory.hasDriver()) {
                attachFailureScreenshot(scenario, DriverFactory.getDriver());
            }
        } finally {
            DriverFactory.quitDriver();
            LOG.info("[{}] Finished scenario '{}' | status={}",
                    Thread.currentThread().getName(), scenario.getName(), scenario.getStatus());
        }
    }

    private void attachFailureScreenshot(Scenario scenario, WebDriver driver) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
            scenario.attach(png, "image/png", "failure-" + safeName);
        } catch (RuntimeException ex) {
            LOG.warn("Could not capture failure screenshot for '{}': {}", scenario.getName(), ex.getMessage());
        }
    }
}
