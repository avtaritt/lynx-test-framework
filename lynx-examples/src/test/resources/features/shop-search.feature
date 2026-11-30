@ui @juiceshop
Feature: Shop search
  Shoppers find products with the search bar.

  Background:
    Given I open the shop home page

  @smoke
  Scenario: Searching shows the same products as the API
    When I search the shop for "apple"
    Then the address bar contains "q=apple"
    And the search heading shows "apple"
    And the shown products match the product API search for "apple"

  Scenario: Searching for an unknown product shows an empty result
    When I search the shop for "lynx-no-such-product"
    Then the search says "No results found"
    And no products are shown
