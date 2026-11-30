@ui @juiceshop
Feature: Shop home page
  Visitors land on the product catalogue and can look at products.

  Background:
    Given I open the shop home page

  @smoke
  Scenario: The home page shows the product catalogue
    Then the page title is "OWASP Juice Shop"
    And the page heading is "All Products"
    And the product "Apple Juice (1000ml)" is shown with its picture

  Scenario: The catalogue size matches the product API
    When I scroll to the page controls
    Then the total number of products matches the product API

  Scenario: Hovering a product shows a hint
    When I hover over the product "Apple Juice (1000ml)"
    Then the hint "Click for more information" is shown

  Scenario: Product details open and close
    When I open the details of "Apple Juice (1000ml)"
    Then the details show the name "Apple Juice (1000ml)" and the price "1.99"
    When I close the product details
    Then the product details are closed
