@api @booker
Feature: Booking API authentication
  The booking API issues a working token only to valid credentials.

  @smoke
  Scenario: Valid credentials receive a working token
    When I log in to the booking API with valid credentials
    Then the response status is 200
    And the token is accepted for updating a booking

  Scenario: An incorrect password is refused
    When I log in to the booking API with an incorrect password
    Then no token is issued because the credentials are bad
