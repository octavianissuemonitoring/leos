#Author: Sapna Khandelwal
#Keywords Summary : Testing different functionalities related to create act in drafting instance

@CustomTemplate
Feature: Custom Template regression features

  @CreationOfCustomTemplate @local @focus
  Scenario: Add and removal of text in citation and recital element in legal Act
    Given navigate to leos application with "User1"
    Then user is on home page
    When click on Create act button
    Then user is on create new legislative document window
    And  collapse all button is displayed in create new legislative document window
    When click on template "SJ-003" in create new legislative document window
    When click on next button in create document page
    And  provide document title "CreationOfCustomTemplate" in create document page
    When tick custom template in create document page
    And  click on create button
    Then user is on act viewer page
    And  chip content container 1 of act header contains "Custom Template"
    When click on milestones tab in act view page
    And click on add button in milestones tab
    When click on milestone type dropdown
    When click on option "Custom Template" from milestone type dropdown
    And  click on create milestone button
    Then successful message contains "Milestone created"
    When click on three dots under actions column of row 1 of milestones table
    When click on option "Publish to DG template catalog" under milestone actions
    Then "Add to catalog" dialog box window is displayed
    And publish to catalog button is disable
    #When add "Food safety" in template name textBox
    #Then publish to catalog button is enable
   #When click on publish to catalog button



