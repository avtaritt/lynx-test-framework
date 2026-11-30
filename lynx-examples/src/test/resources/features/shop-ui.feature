@ui @juiceshop
Feature: Shop website
  OWASP Juice Shop in the browser: browsing, searching and logging in.

  @smoke
  Scenario: A visitor browses, inspects and searches products
    Given I open the shop home page
    Then the page title is "OWASP Juice Shop"
    And the page heading is "All Products"
    And the product "Apple Juice (1000ml)" is shown with its picture
    When I hover over the product "Apple Juice (1000ml)"
    Then the hint "Click for more information" is shown
    When I open the details of "Apple Juice (1000ml)"
    Then the details show the name "Apple Juice (1000ml)" and the price "1.99"
    When I close the product details
    Then the product details are closed
    When I scroll to the page controls
    Then the total number of products matches the product API
    When I search the shop for "apple"
    Then the address bar contains "q=apple"
    And the search heading shows "apple"
    And the shown products match the product API search for "apple"
    When I search the shop for "lynx-no-such-product"
    Then the search says "No results found"
    And no products are shown

  @smoke
  Scenario: Wrong passwords are refused and customers can log in and out
    Given I open the shop login page
    When I log in to the shop as "admin@juice-sh.op" with password "wrong-password"
    Then the shop login error "Invalid email or password." is shown
    And I am still on the shop login page
    And the shop password field hides what I type
    Given I am logged in to the shop as a new customer
    Then the account menu shows my email
    When I log out of the shop
    Then the account menu offers the login option
