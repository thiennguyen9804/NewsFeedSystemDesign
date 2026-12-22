Feature: News Feed Publishing and Retrieval

  Scenario: Publish a post and retrieve it in hydrated feed
    Given user "author-1" is followed by "follower-1"
    When "author-1" publishes a post with content "Hello Cucumber"
    Then the publish response status is 201
    And "follower-1" retrieves their feed containing "Hello Cucumber"

  Scenario: Unauthenticated feed request is rejected
    When an unauthenticated user requests the feed
    Then the response status is 403
