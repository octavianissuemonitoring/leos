#Author: Rizwan
#Keywords Summary : Testing different functionalities for details tab in act viewer page

@detailsTabFeature
Feature:details tab feature

  Background:
    Given navigate to edit application with "User3"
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
    Then click on drafts tab in act view page
    And click on cover page link present in act viewer page
    Then text of eeaRelevance container of cover page is "(Text with EEA relevance)"
    When click on act view link in breadcrumb item
    Then user is on act viewer page
    When click on legal act link present in act viewer page
    Then text of eeaRelevance container of preface of bill is "(Text with EEA relevance)"
    When click on act view link in breadcrumb item
    When click on details tab in act view page
    Then active tab name is "Details"
    When untick eea relevance
    Then EEA Relevance is unticked in details tab
    When click save button of detailsTabPage
    And click on drafts tab in act view page
    And click on cover page link present in act viewer page
    Then user is on cover page
    And  eeaRelevance container is not present in cover page
    When click on close button present in cover page
    Then user is on act viewer page
    When click on legal act link present in act viewer page
    Then user is on legal act page
    And  eeaRelevance container is not present in legal act page


#    When tick Authentic Language


