@ui @juiceshop
Feature: Shop login
  Customers log in and out of the shop.

  Scenario: A wrong password is rejected
    Given I open the shop login page
    When I log in to the shop as "admin@juice-sh.op" with password "wrong-password"
    Then the shop login error "Invalid email or password." is shown
    And I am still on the shop login page
    And the shop password field hides what I type

  @smoke
  Scenario: A new customer can log in and log out
    Given I am logged in to the shop as a new customer
    Then the account menu shows my email
    When I log out of the shop
    Then the account menu offers the login option
