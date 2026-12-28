package com.qa.architecture.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for the Dashboard screen shown after a successful login.
 */
public class DashboardPage extends BasePage {

    private static final By WELCOME_HEADING = By.id("welcome-heading");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By CATEGORY_SELECT = By.id("category-select");
    private static final By ITEM_TITLE = By.cssSelector(".item-card .item-title");
    private static final By ITEM_COUNT = By.id("item-count");
    private static final By EMPTY_STATE = By.id("empty-state");
    private static final By LOGOUT_BUTTON = By.id("logout-btn");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return waitForUrlContains("dashboard.html") && isVisible(WELCOME_HEADING);
    }

    public String getWelcomeHeading() {
        return getText(WELCOME_HEADING);
    }

    public DashboardPage searchItems(String query) {
        type(SEARCH_INPUT, query);
        return this;
    }

    public DashboardPage clearSearch() {
        WebElement input = waitForVisible(SEARCH_INPUT);
        input.clear();
        // Trigger an input event so the client-side filter refreshes cleanly on clear.
        input.sendKeys(Keys.SPACE, Keys.BACK_SPACE);
        return this;
    }

    public DashboardPage selectCategory(String category) {
        selectByVisibleText(CATEGORY_SELECT, category);
        return this;
    }

    public List<String> getVisibleItemNames() {
        return findAll(ITEM_TITLE).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    public int getDisplayedCountBadge() {
        String text = getText(ITEM_COUNT);
        return Integer.parseInt(text);
    }

    public boolean isEmptyStateVisible() {
        return isVisible(EMPTY_STATE);
    }

    public boolean isEmptyStateHidden() {
        return waitForInvisible(EMPTY_STATE);
    }

    public void clickLogout() {
        click(LOGOUT_BUTTON);
    }
}
