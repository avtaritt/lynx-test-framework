@api @booker
Feature: Bookings from test data
  Booking details live in testdata/bookings.json, so new cases need no code.

  Scenario Outline: A booking from the test data is stored exactly as sent
    Given the booking "<booking>" from the test data
    When I create the booking
    Then the booking can be retrieved with exactly the same details

    Examples:
      | booking      |
      | weekend-stay |
      | long-stay    |
      | no-deposit   |
      | unicode-name |
