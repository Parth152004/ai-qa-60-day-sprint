package com.qa.architecture.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the Login screen.
 *
 * <p>Uses {@link By} locators instead of {@code @FindBy}/{@code PageFactory} so elements are
 * located freshly on every explicit wait, reducing {@code StaleElementReferenceException}.
 * Assertions are intentionally kept out of Page Objects and placed in step definitions.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-btn");
    private static final By ERROR_MESSAGE = By.id("error-message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        driver.get(normalizedBase + "/index.html");
        waitForVisible(USERNAME_INPUT);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(USERNAME_INPUT, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(PASSWORD_INPUT, password);
        return this;
    }

    public void clickLogin() {
        click(LOGIN_BUTTON);
    }

    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public boolean isErrorVisible() {
        return isVisible(ERROR_MESSAGE);
    }

    public boolean isLoginFormVisible() {
        return isVisible(LOGIN_BUTTON);
    }

    public boolean isLoaded() {
        return waitForUrlContains("index.html") && isLoginFormVisible();
    }
}
