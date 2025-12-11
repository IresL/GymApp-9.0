Feature: Authentication

  @component
  Scenario: Successful login
    Given existing user with username "user1" and password "pass1"
    When client sends login request with username "user1" and password "pass1"
    Then login response status should be 200
