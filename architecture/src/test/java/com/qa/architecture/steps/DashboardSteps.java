package com.qa.architecture.steps;

import com.qa.architecture.context.TestContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for {@code features/dashboard.feature}.
 *
 * <p>Demonstrates reusing login behavior via Page Objects, {@link DataTable} conversion,
 * dropdown filtering, dynamic search, empty-state verification, and logout.
 */
public class DashboardSteps {

    private final TestContext context;

    public DashboardSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is logged in as {string} with password {string}")
    public void theUserIsLoggedInAsWithPassword(String username, String password) {
        context.setActiveUsername(username);
        context.loginPage().open(context.getBaseUrl()).loginAs(username, password);
        assertTrue(context.dashboardPage().isLoaded(), "Expected dashboard to load after login.");
    }

    @When("the user filters by category {string}")
    public void theUserFiltersByCategory(String category) {
        context.dashboardPage().selectCategory(category);
    }

    @When("the user searches for {string}")
    public void theUserSearchesFor(String query) {
        context.dashboardPage().searchItems(query);
    }

    @When("the user clears the search box")
    public void theUserClearsTheSearchBox() {
        context.dashboardPage().clearSearch();
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        context.dashboardPage().clickLogout();
    }

    @Then("the dashboard should show {int} tool(s)")
    public void theDashboardShouldShowTools(int expectedCount) {
        assertEquals(expectedCount, context.dashboardPage().getDisplayedCountBadge(),
                "Mismatch in dashboard item count badge.");
        assertEquals(expectedCount, context.dashboardPage().getVisibleItemNames().size(),
                "Mismatch in rendered tool cards.");
    }

    @Then("the visible tools should be:")
    public void theVisibleToolsShouldBe(DataTable expectedToolsTable) {
        List<String> expectedTools = expectedToolsTable.asList(String.class);
        assertEquals(expectedTools, context.dashboardPage().getVisibleItemNames());
    }

    @Then("the empty state message should be visible")
    public void theEmptyStateMessageShouldBeVisible() {
        assertTrue(context.dashboardPage().isEmptyStateVisible(),
                "Expected empty state message when no tools match.");
    }

    @Then("the empty state message should not be visible")
    public void theEmptyStateMessageShouldNotBeVisible() {
        assertTrue(context.dashboardPage().isEmptyStateHidden(),
                "Expected empty state message to be hidden when tools are visible.");
    }
}
