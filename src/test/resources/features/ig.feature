Feature: Launch Instagram app

  Background:
    Given I start the iOS driver
    When I launch the Instagram app
    Then I should land on the Instagram feed

  @test1
  Scenario: Open Instagram and verify feed screen
    # Background already covers everything

  @test2
  Scenario: Navigate to Profile tab
    And I tap on the Profile tab
    Then I should see my profile page

  @test3
Scenario: Open the Following list and pick the latest user
  And I tap on the Profile tab
  Then I should see my profile page
  And I tap on the Following button
  And I unfollow exactly 150 users who don’t follow me back by scrolling down 17 times

