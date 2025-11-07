#Author: Rizwan
#Keywords Summary : Testing different functionalities for details tab in act viewer page

@detailsTabFeature
Feature:details tab feature

  Background:
    Given navigate to leos application with "remoteUser3"
    Then user is on home page
    When click on Create act button
    Then user is on create new legislative document window

  @generalSection @nonlocal
  Scenario: Verify general section in details tab
    When click on template "SJ-003" in create new legislative document window
    When click on next button in create document page
    When provide document title "Autonomous act" in create document page
    When click on create button
    Then user is on act viewer page
    When click on details tab in act view page
    Then active tab name is "Details"
    When tick eea relevance
    When click save button of detailsTabPage
    Then ck editor window is displayed
#    When tick Authentic Language


