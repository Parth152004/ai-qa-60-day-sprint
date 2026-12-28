@login
Feature: User Login
  As a QA portal user
  I want to sign in with valid credentials
  So that I can access the automation dashboard

  Background:
    Given the user is on the login page

  @smoke
  Scenario: Valid admin login opens the dashboard
    When the user logs in with username "admin" and password "Admin@123"
    Then the user should be redirected to the dashboard
    And the welcome heading should be "Welcome, Admin User"

  @regression
  Scenario Outline: Multiple valid accounts can sign in
    When the user logs in with username "<username>" and password "<password>"
    Then the user should be redirected to the dashboard
    And the welcome heading should be "<welcomeHeading>"

    Examples:
      | username | password  | welcomeHeading       |
      | admin    | Admin@123 | Welcome, Admin User  |
      | tester   | Qa@12345  | Welcome, QA Engineer |

  @negative @regression
  Scenario Outline: Invalid or blank credentials show an error message
    When the user logs in with username "<username>" and password "<password>"
    Then the login error message should be "<errorMessage>"
    And the user should remain on the login page

    Examples:
      | username | password   | errorMessage                       |
      | admin    | WrongPass! | Invalid username or password.      |
      | unknown  | Admin@123  | Invalid username or password.      |
      |          | Admin@123  | Username and password are required.|
      | admin    |            | Username and password are required.|
