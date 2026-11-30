@ui @practice
Feature: Frames, shadow DOM, tabs, alerts and cookies
  Switching between the places a page can hide things.

  Scenario: Nested frames can be read one by one
    Given I open the practice page "/nested_frames"
    Then the middle frame says "MIDDLE"
    And the left frame says "LEFT"
    And the bottom frame says "BOTTOM"

  Scenario: An inline frame can be typed into
    Given I open the practice page "/iframes_advanced"
    When I type "Lynx" into the inline frame
    Then the inline frame says "Hello from srcdoc" and holds "Lynx"

  Scenario: A frame inside a shadow root can be reached
    Given I open the practice page "/iframes_advanced"
    Then the frame inside the shadow root says "Frame: shadow"

  Scenario: Elements inside nested and closed shadow roots can be used
    Given I open the practice page "/shadowdom_advanced"
    When I click the button inside the nested shadow roots
    Then the shadow result is "You clicked the button in the inner shadow root"
    And the closed shadow root says "This text is in a closed shadow root"
    When I type "Lynx" into the closed shadow root
    Then the closed shadow root input holds "Lynx"

  Scenario: A link that opens a new tab can be followed and closed
    Given I open the practice page "/windows"
    When I click the link that opens a new tab
    Then the number of open tabs is 2
    When I switch to the tab titled "New Window"
    Then the page title is "New Window"
    And the tab heading is "New Window"
    When I close the tab
    Then the page title is "The Internet"
    And the number of open tabs is 1

  Scenario: A new tab can be opened and the main tab found again
    Given I open the practice page "/windows"
    When I open the practice page "/tables" in a new tab
    And I switch to the newest tab
    Then the address bar contains "/tables"
    When I switch to the main tab
    Then the address bar contains "/windows"

  Scenario: A simple alert can be accepted
    Given I open the practice page "/javascript_alerts"
    When I click the button "Click for JS Alert"
    Then the alert says "I am a JS Alert" and I accept it
    And the result says "You successfully clicked an alert"

  Scenario: A confirm box can be dismissed
    Given I open the practice page "/javascript_alerts"
    When I click the button "Click for JS Confirm"
    Then the alert says "I am a JS Confirm" and I dismiss it
    And the result says "You clicked: Cancel"

  Scenario: A prompt can be answered
    Given I open the practice page "/javascript_alerts"
    When I click the button "Click for JS Prompt"
    And I answer the prompt with "Lynx"
    Then the result says "You entered: Lynx"

  Scenario: A right click opens the context menu alert
    Given I open the practice page "/context_menu"
    When I right click the hot spot
    Then the alert says "You selected a context menu" and I accept it

  Scenario: Accepting the cookie banner stores the choice
    Given I open the practice page "/cookie_consent"
    Then the cookie banner is shown
    When I accept all cookies
    Then the consent status is "Analytics cookies: allowed"
    And the browser cookie "cookie_consent" is "all"
    And the cookie banner is not shown
    When I delete the browser cookie "cookie_consent"
    And I reload the page
    Then the cookie banner is shown

  Scenario: A cookie set by the test changes the page
    Given I open the practice page "/cookie_consent"
    When I set the browser cookie "cookie_consent" to "necessary"
    And I reload the page
    Then the consent status is "Analytics cookies: blocked"
    And the cookie banner is not shown
    When I delete all browser cookies
    And I reload the page
    Then the cookie banner is shown
