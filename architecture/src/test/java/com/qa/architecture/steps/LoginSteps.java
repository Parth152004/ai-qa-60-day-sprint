package com.qa.architecture.steps;

import com.qa.architecture.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for {@code features/login.feature}.
 *
 * <p>Keeps steps thin: delegates UI actions to Page Objects and keeps assertions here.
 */
public class LoginSteps {

    private final TestContext context;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        context.loginPage().open(context.getBaseUrl());
        assertTrue(context.loginPage().isLoginFormVisible(), "Expected the login form to be visible.");
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWithUsernameAndPassword(String username, String password) {
        context.setActiveUsername(username);
        context.loginPage().loginAs(username, password);
    }

    @Then("the user should be redirected to the dashboard")
    public void theUserShouldBeRedirectedToTheDashboard() {
        assertTrue(context.dashboardPage().isLoaded(),
                "Expected dashboard to load for user: " + context.getActiveUsername());
    }

    @Then("the welcome heading should be {string}")
    public void theWelcomeHeadingShouldBe(String expectedHeading) {
        assertEquals(expectedHeading, context.dashboardPage().getWelcomeHeading());
    }

    @Then("the login error message should be {string}")
    public void theLoginErrorMessageShouldBe(String expectedMessage) {
        assertTrue(context.loginPage().isErrorVisible(), "Expected an error message banner to appear.");
        assertEquals(expectedMessage, context.loginPage().getErrorMessage());
    }

    @Then("the user should remain on the login page")
    public void theUserShouldRemainOnTheLoginPage() {
        assertTrue(context.loginPage().isLoaded(), "Expected user to be on index.html with the login form visible.");
    }
}
