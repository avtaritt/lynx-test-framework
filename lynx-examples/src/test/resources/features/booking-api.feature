@api @booker
Feature: Booking API
  Restful-Booker: tokens, the full life of a booking, protection, errors and data-driven bookings.

  @smoke
  Scenario: The service is up and only valid credentials get a working token
    When I check the booking service health
    Then the response status is 201
    When I log in to the booking API with valid credentials
    Then the response status is 200
    And the response matches the schema "schemas/booker-token.json"
    And the token is accepted for updating a booking
    When I log in to the booking API with an incorrect password
    Then no token is issued because the credentials are bad

  @smoke
  Scenario: A booking is created, found, updated and deleted
    Given a guest booking for "Asha Tester" costing 150 with deposit paid from "2026-12-01" to "2026-12-05"
    When I create the booking
    Then the booking can be retrieved with exactly the same details
    When I fetch the booking by its id
    Then the response status is 200
    And the response matches the schema "schemas/booking.json"
    And the response has these values:
      | firstname            | Asha       |
      | lastname             | Tester     |
      | totalprice           | 150        |
      | depositpaid          | true       |
      | bookingdates.checkin | 2026-12-01 |
    And the response field "totalprice" is the number 150
    And the response arrives within 5000 ms
    When I search bookings by the guest's name
    Then the search finds the booking
    When I change the total price to 275 with a valid token
    Then the booking now has a total price of 275 and all other details unchanged
    When I change the first name to "Maya" with a valid token
    Then the booking now has the first name "Maya" and all other details unchanged
    When I delete the booking with a valid token
    Then the response status is 201
    And the booking can no longer be found

  Scenario: Changes without a valid token are refused and nothing changes
    Given the booking "weekend-stay" from the test data
    And the booking exists
    When I try to change the total price to 999 without a token
    Then the response status is 403
    And the booking is unchanged
    When I try to change the total price to 999 with the token "not-a-real-token"
    Then the response status is 403
    And the booking is unchanged
    When I try to delete the booking without a token
    Then the response status is 403
    And the booking is unchanged

  Scenario: Bad requests are rejected
    When I fetch the booking with id 999999999
    Then the response status is 404
    When I create a booking with only a first name
    Then the response status is 500
    When I send malformed JSON as a new booking
    Then the response status is 400

  Scenario Outline: A booking from the test data is stored exactly and can be found
    Given the booking "<booking>" from the test data with a unique last name
    When I create the booking
    Then the booking can be retrieved with exactly the same details
    When I search bookings by the guest's name
    Then the search finds the booking

    Examples:
      | booking      |
      | weekend-stay |
      | long-stay    |
      | no-deposit   |
      | unicode-name |
