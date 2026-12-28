package com.qa.architecture.context;

import com.qa.architecture.driver.DriverFactory;
import com.qa.architecture.pages.DashboardPage;
import com.qa.architecture.pages.LoginPage;

/**
 * Per-scenario dependency container managed by {@code cucumber-picocontainer}.
 *
 * <p>PicoContainer creates a brand-new {@code TestContext} instance for every scenario and injects
 * it into hooks and step definition classes that declare it in their constructor. That lets steps
 * share scenario state (pages, baseUrl, current user) cleanly without static mutable fields,
 * keeping parallel execution completely isolated.
 */
public class TestContext {

    private String baseUrl;
    private String activeUsername;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;

    public String getBaseUrl() {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Base URL has not been configured for this scenario.");
        }
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getActiveUsername() {
        return activeUsername;
    }

    public void setActiveUsername(String activeUsername) {
        this.activeUsername = activeUsername;
    }

    public LoginPage loginPage() {
        if (loginPage == null) {
            loginPage = new LoginPage(DriverFactory.getDriver());
        }
        return loginPage;
    }

    public DashboardPage dashboardPage() {
        if (dashboardPage == null) {
            dashboardPage = new DashboardPage(DriverFactory.getDriver());
        }
        return dashboardPage;
    }
}
