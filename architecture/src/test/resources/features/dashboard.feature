@dashboard
Feature: Automation Dashboard
  As a signed-in QA user
  I want to browse, filter, and search automation tools
  So that I can quickly find what I need

  Background:
    Given the user is logged in as "admin" with password "Admin@123"

  @smoke
  Scenario: Dashboard displays all automation tools by default
    Then the dashboard should show 6 tools
    And the visible tools should be:
      | Selenium WebDriver |
      | Cucumber BDD       |
      | JUnit Platform     |
      | Apache Maven       |
      | Playwright         |
      | TestNG             |

  @regression
  Scenario: Filter automation tools by category
    When the user filters by category "Browser"
    Then the dashboard should show 2 tools
    And the visible tools should be:
      | Selenium WebDriver |
      | Playwright         |

  @regression
  Scenario: Search tools, view empty state, and clear search
    When the user searches for "Cucumber"
    Then the dashboard should show 1 tool
    And the visible tools should be:
      | Cucumber BDD |
    When the user searches for "nonexistent-tool"
    Then the dashboard should show 0 tools
    And the empty state message should be visible
    When the user clears the search box
    Then the dashboard should show 6 tools
    And the empty state message should not be visible

  @smoke
  Scenario: Logging out returns the user to the login screen
    When the user logs out
    Then the user should remain on the login page
