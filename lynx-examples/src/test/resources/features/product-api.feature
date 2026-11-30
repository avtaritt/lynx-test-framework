@api @juiceshop
Feature: Product API
  Shoppers can search the catalogue through the API.

  @smoke
  Scenario: Searching for a product name finds it
    When I search the product API for "apple"
    Then the results include "Apple Juice (1000ml)"

  Scenario: Searching for an unknown product finds nothing
    When I search the product API for "lynx-no-such-product"
    Then the search returns no products

  Scenario: Every catalogue product has a name and a positive price
    When I fetch the product catalogue
    Then every product has a name and a price above zero

  Scenario: A search with extra headers returns JSON quickly
    When I search the product API for "apple" asking for English
    Then the response status is 200
    And the response header "Content-Type" contains "application/json"
    And the response field "status" is "success"
    And the response arrives within 5000 ms

  Scenario: A bearer token opens the customer's own basket
    Given a new shop customer is registered through the API
    When the customer logs in through the API
    And I open the customer's basket using the bearer token
    Then the API returns the customer's own basket

  Scenario: The basket is refused without a token
    Given a new shop customer is registered through the API
    When the customer logs in through the API
    And I open the customer's basket without a token
    Then the response status is 401
