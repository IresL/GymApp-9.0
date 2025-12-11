Feature: Training integration

  @integration
  Scenario: Create training and update workload summary
    Given system is running
    When client creates training for trainer "trainer1" and trainee "trainee1" with duration 60
    Then trainer workload summary for trainer "trainer1" should contain duration 60
