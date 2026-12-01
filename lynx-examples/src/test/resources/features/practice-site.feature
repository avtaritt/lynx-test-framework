@practice
Feature: Practice site
  The Internet: every Lynx API technique and browser skill on one practice site.

  @api
  Scenario: Basic auth, forms, redirects, uploads and HEAD requests over the API
    When I open the basic auth page as "admin" with password "admin"
    Then the response status is 200
    And the response body contains "Congratulations"
    When I open the basic auth page as "admin" with password "wrong"
    Then the response status is 401
    When I post the login form as "tomsmith" with password "SuperSecretPassword!"
    Then the response redirects to "/secure"
    When I upload the file "lynx-api-upload.txt" through the API
    Then the response status is 200
    And the response body contains "lynx-api-upload.txt"
    When I send a HEAD request to the practice site
    Then the response status is 200
    And the response header "Content-Type" contains "text/html"

  @ui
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

  @ui
  Scenario: Form fields, keys, checkboxes and wrong passwords
    Given I open the practice page "/login"
    When I type "something wrong" into the username field
    And I clear the username field with the keyboard
    Then the username field is empty
    When I type the username "tomsmith" "normally" and the password "wrong"
    And I press the login button
    Then the flash message says "Your password is invalid!"
    When I open the practice page "/key_presses"
    And I press "SPACE" in the key field
    Then the result says "You entered: SPACE"
    When I press "TAB" on the page
    Then the result says "You entered: TAB"
    When I open the practice page "/checkboxes"
    And I tick checkbox 1
    And I clear checkbox 2
    Then checkbox 1 is ticked
    And checkbox 2 is not ticked

  @ui
  Scenario: A renamed field is healed and the heal is reported
    Given I open the practice page "/login"
    When I type "first" into the username field
    And the developers rename the username field to "user-name"
    And I type "tomsmith" into the username field while self-healing warns
    Then the username field was healed to "id=user-name"
    And the field with id "user-name" holds "tomsmith"

  @ui
  Scenario: Every kind of dropdown and a file upload
    Given I open the practice page "/dropdown"
    Then the dropdown offers "Please select an option, Option 1, Option 2"
    When I choose "Option 2" from the dropdown by text
    Then the dropdown shows "Option 2"
    When I choose "1" from the dropdown by value
    Then the dropdown shows "Option 1"
    When I choose number 2 from the dropdown
    Then the dropdown shows "Option 2"
    When I open the practice page "/multiple_dropdown"
    And I choose "Option 1, Option 3" from the multi-select list
    Then the multi-select list shows "Option 1, Option 3"
    When I clear the multi-select list
    Then the multi-select list shows nothing
    When I open the practice page "/custom_dropdown"
    And I choose "Mango" from the fruit list
    Then the result says "Selected: mango"
    When I open the practice page "/upload"
    And I upload a file called "lynx-upload.txt"
    Then the upload page lists "lynx-upload.txt"

  @ui
  Scenario: Frames and shadow DOM
    Given I open the practice page "/nested_frames"
    Then the middle frame says "MIDDLE"
    And the left frame says "LEFT"
    And the bottom frame says "BOTTOM"
    When I open the practice page "/iframes_advanced"
    And I type "Lynx" into the inline frame
    Then the inline frame says "Hello from srcdoc" and holds "Lynx"
    And the frame inside the shadow root says "Frame: shadow"
    When I open the practice page "/shadowdom_advanced"
    And I click the button inside the nested shadow roots
    Then the shadow result is "You clicked the button in the inner shadow root"
    And the closed shadow root says "This text is in a closed shadow root"
    When I type "Lynx" into the closed shadow root
    Then the closed shadow root input holds "Lynx"

  @ui
  Scenario: Tabs, alerts and the context menu
    Given I open the practice page "/windows"
    When I click the link that opens a new tab
    Then the number of open tabs is 2
    When I switch to the tab titled "New Window"
    Then the page title is "New Window"
    And the tab heading is "New Window"
    When I close the tab
    Then the page title is "The Internet"
    And the number of open tabs is 1
    When I open the practice page "/tables" in a new tab
    And I switch to the newest tab
    Then the address bar contains "/tables"
    When I switch to the main tab
    Then the address bar contains "/windows"
    When I open the practice page "/javascript_alerts"
    And I click the button "Click for JS Alert"
    Then the alert says "I am a JS Alert" and I accept it
    And the result says "You successfully clicked an alert"
    When I click the button "Click for JS Confirm"
    Then the alert says "I am a JS Confirm" and I dismiss it
    And the result says "You clicked: Cancel"
    When I click the button "Click for JS Prompt"
    And I answer the prompt with "Lynx"
    Then the result says "You entered: Lynx"
    When I open the practice page "/context_menu"
    And I right click the hot spot
    Then the alert says "You selected a context menu" and I accept it

  @ui
  Scenario: Cookies and the cookie banner
    Given I open the practice page "/cookie_consent"
    Then the cookie banner is shown
    When I accept all cookies
    Then the consent status is "Analytics cookies: allowed"
    And the browser cookie "cookie_consent" is "all"
    And the cookie banner is not shown
    When I delete the browser cookie "cookie_consent"
    And I reload the page
    Then the cookie banner is shown
    When I set the browser cookie "cookie_consent" to "necessary"
    And I reload the page
    Then the consent status is "Analytics cookies: blocked"
    And the cookie banner is not shown
    When I delete all browser cookies
    And I reload the page
    Then the cookie banner is shown

  @ui
  Scenario: Explicit, fluent and implicit waits
    Given I open the practice page "/dynamic_loading/1"
    When I press start
    Then after an explicit wait the page says "Hello World!"
    When I open the practice page "/dynamic_loading/2"
    And I press start
    Then after a fluent wait the page says "Hello World!"
    When I open the practice page "/dynamic_loading/2"
    And I press start
    Then after an implicit wait the page says "Hello World!"
    When I open the practice page "/dynamic_controls"
    Then the text field is disabled
    When I enable the text field
    Then the controls message is "It's enabled!"
    And the text field is enabled
    When I type "Lynx" into the text field
    Then the text field holds "Lynx"

  @ui
  Scenario: Elements are added, dragged, hovered, read and scrolled to
    Given I open the practice page "/add_remove_elements/"
    When I add 3 elements
    Then there are 3 added elements
    When I remove one element
    Then there are 2 added elements
    When I open the practice page "/drag_and_drop"
    And I drag column A onto column B
    Then the first column is "B" and the second column is "A"
    When I open the practice page "/hovers"
    And I hover over user 2
    Then user 2 shows the caption "name: user2"
    When I open the practice page "/tables"
    Then table 1 has 4 rows
    And table 1 row 1 column 1 is "Smith"
    And the "Email" column of table 1 contains "jsmith@gmail.com"
    And a picture of table 1 can be taken
    And the page source mentions "Data Tables"
    When I open the practice page "/floating_menu"
    And I resize the browser to 1000 by 700
    And I scroll to the bottom of the page
    Then the page is scrolled down
    And the floating menu is still shown
    When I scroll to the top of the page
    Then the page is at the top

  @ui @needs-display
  Scenario: Copy, paste and the system clipboard
    Given I open the practice page "/login"
    When I paste "tomsmith" into the username field
    Then the username field holds "tomsmith"
    When I copy the username into the password field
    Then the password field holds "tomsmith"
