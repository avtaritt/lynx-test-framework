@api @practice
Feature: API techniques on the practice site
  Basic authentication, forms, redirects, uploads and HEAD requests.

  Scenario: Basic authentication with the right password is accepted
    When I open the basic auth page as "admin" with password "admin"
    Then the response status is 200
    And the response body contains "Congratulations"

  Scenario: Basic authentication with a wrong password is refused
    When I open the basic auth page as "admin" with password "wrong"
    Then the response status is 401

  Scenario: A posted login form redirects to the secure area
    When I post the login form as "tomsmith" with password "SuperSecretPassword!"
    Then the response redirects to "/secure"

  Scenario: A file can be uploaded through the API
    When I upload the file "lynx-api-upload.txt" through the API
    Then the response status is 200
    And the response body contains "lynx-api-upload.txt"

  Scenario: A HEAD request returns only headers
    When I send a HEAD request to the practice site
    Then the response status is 200
    And the response header "Content-Type" contains "text/html"
