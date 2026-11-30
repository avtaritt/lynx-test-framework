@api @booker
Feature: Bookings
  Guests can book a stay, and only authorised users can change or delete a booking.

  Background:
    Given a guest booking for "Asha Tester" costing 150 with deposit paid from "2026-12-01" to "2026-12-05"

  @smoke
  Scenario: The booking service is up
    When I check the booking service health
    Then the response status is 201

  @smoke
  Scenario: A created booking is returned exactly as sent
    When I create the booking
    Then the booking can be retrieved with exactly the same details

  Scenario: A booking fetched by its id matches the schema
    Given the booking exists
    When I fetch the booking by its id
    Then the response status is 200
    And the response matches the schema "schemas/booking.json"
    And the response field "firstname" is "Asha"
    And the response field "totalprice" is the number 150
    And the response arrives within 5000 ms

  Scenario: A full update changes only what was asked
    Given the booking exists
    When I change the total price to 275 with a valid token
    Then the booking now has a total price of 275 and all other details unchanged

  Scenario: A partial update changes only the first name
    Given the booking exists
    When I change the first name to "Maya" with a valid token
    Then the booking now has the first name "Maya" and all other details unchanged

  @smoke
  Scenario: An update without a token is refused and nothing changes
    Given the booking exists
    When I try to change the total price to 999 without a token
    Then the response status is 403
    And the booking is unchanged

  Scenario: A deleted booking is gone
    Given the booking exists
    When I delete the booking with a valid token
    Then the response status is 201
    And the booking can no longer be found
