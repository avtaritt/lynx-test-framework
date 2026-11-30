@ui @practice
Feature: Forms on the practice site
  The different ways Lynx can type, tick, choose and upload.

  Scenario Outline: Logging in works whichever way the username is typed
    Given I open the practice page "/login"
    When I type the username "tomsmith" "<how>" and the password "SuperSecretPassword!"
    And I press the login button
    Then the flash message says "You logged into a secure area!"
    And the secure area greets "tomsmith"

    Examples:
      | how                   |
      | normally              |
      | slowly                |
      | with keyboard actions |
      | with JavaScript       |
      | in two parts          |

  Scenario: A wrong password is rejected
    Given I open the practice page "/login"
    When I type the username "tomsmith" "normally" and the password "wrong"
    And I press the login button
    Then the flash message says "Your password is invalid!"

  Scenario: Typed text can be cleared with the keyboard
    Given I open the practice page "/login"
    When I type "something wrong" into the username field
    And I clear the username field with the keyboard
    Then the username field is empty

  @needs-display
  Scenario: Text can be copied from one field and pasted into another
    Given I open the practice page "/login"
    When I type "tomsmith" into the username field
    And I copy the username into the password field
    Then the password field holds "tomsmith"

  @needs-display
  Scenario: Text can be pasted from the clipboard
    Given I open the practice page "/login"
    When I paste "tomsmith" into the username field
    Then the username field holds "tomsmith"

  Scenario: Key presses are recognised
    Given I open the practice page "/key_presses"
    When I press "SPACE" in the key field
    Then the result says "You entered: SPACE"
    When I press "TAB" on the page
    Then the result says "You entered: TAB"

  Scenario: Checkboxes can be ticked and cleared
    Given I open the practice page "/checkboxes"
    When I tick checkbox 1
    And I clear checkbox 2
    Then checkbox 1 is ticked
    And checkbox 2 is not ticked

  Scenario: A dropdown can be chosen by text, value and position
    Given I open the practice page "/dropdown"
    Then the dropdown offers "Please select an option, Option 1, Option 2"
    When I choose "Option 2" from the dropdown by text
    Then the dropdown shows "Option 2"
    When I choose "1" from the dropdown by value
    Then the dropdown shows "Option 1"
    When I choose number 2 from the dropdown
    Then the dropdown shows "Option 2"

  Scenario: Several options can be chosen in a multi-select list
    Given I open the practice page "/multiple_dropdown"
    When I choose "Option 1, Option 3" from the multi-select list
    Then the multi-select list shows "Option 1, Option 3"
    When I clear the multi-select list
    Then the multi-select list shows nothing

  Scenario: A custom dropdown made of divs can be used
    Given I open the practice page "/custom_dropdown"
    When I choose "Mango" from the fruit list
    Then the result says "Selected: mango"

  Scenario: A file can be uploaded from the browser
    Given I open the practice page "/upload"
    When I upload a file called "lynx-upload.txt"
    Then the upload page lists "lynx-upload.txt"
