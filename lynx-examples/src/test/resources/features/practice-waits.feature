@ui @practice
Feature: Waits and moving elements
  Explicit, fluent and implicit waits, plus drag, hover, tables and scrolling.

  Scenario: An explicit wait sees a hidden element appear
    Given I open the practice page "/dynamic_loading/1"
    When I press start
    Then after an explicit wait the page says "Hello World!"

  Scenario: A fluent wait sees an element that is added later
    Given I open the practice page "/dynamic_loading/2"
    When I press start
    Then after a fluent wait the page says "Hello World!"

  Scenario: An implicit wait sees an element that is added later
    Given I open the practice page "/dynamic_loading/2"
    When I press start
    Then after an implicit wait the page says "Hello World!"

  Scenario: A disabled field becomes usable
    Given I open the practice page "/dynamic_controls"
    Then the text field is disabled
    When I enable the text field
    Then the controls message is "It's enabled!"
    And the text field is enabled
    When I type "Lynx" into the text field
    Then the text field holds "Lynx"

  Scenario: Elements can be added and removed
    Given I open the practice page "/add_remove_elements/"
    When I add 3 elements
    Then there are 3 added elements
    When I remove one element
    Then there are 2 added elements

  Scenario: Columns can be swapped by drag and drop
    Given I open the practice page "/drag_and_drop"
    When I drag column A onto column B
    Then the first column is "B" and the second column is "A"

  Scenario: Hovering shows hidden details
    Given I open the practice page "/hovers"
    When I hover over user 2
    Then user 2 shows the caption "name: user2"

  Scenario: Table cells and columns can be read
    Given I open the practice page "/tables"
    Then table 1 has 4 rows
    And table 1 row 1 column 1 is "Smith"
    And the "Email" column of table 1 contains "jsmith@gmail.com"
    And a picture of table 1 can be taken
    And the page source mentions "Data Tables"

  Scenario: The page can be scrolled to the bottom and back
    Given I open the practice page "/floating_menu"
    When I resize the browser to 1000 by 700
    And I scroll to the bottom of the page
    Then the page is scrolled down
    And the floating menu is still shown
    When I scroll to the top of the page
    Then the page is at the top
