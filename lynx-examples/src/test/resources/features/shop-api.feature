@api @juiceshop
Feature: Shop API
  OWASP Juice Shop: product search and a customer's protected basket.

  @smoke
  Scenario: The product catalogue can be listed and searched
    When I fetch the product catalogue
    Then every product has a name and a price above zero
    When I search the product API for "apple"
    Then the response matches the schema "schemas/product-search.json"
    And the results include "Apple Juice (1000ml)"
    When I search the product API for "apple" asking for English
    Then the response status is 200
    And the response header "Content-Type" contains "application/json"
    And the response field "status" is "success"
    And the response arrives within 5000 ms
    When I search the product API for "lynx-no-such-product"
    Then the search returns no products

  @smoke
  Scenario: Only the customer's own token opens their basket
    Given a new shop customer is registered through the API
    When the customer logs in through the API
    And I open the customer's basket using the bearer token
    Then the API returns the customer's own basket
    And the response matches the schema "schemas/basket.json"
    When I open the customer's basket without a token
    Then the response status is 401
    When I log in to the shop API with a wrong password
    Then the response status is 401
    And the response body contains "Invalid email or password."
