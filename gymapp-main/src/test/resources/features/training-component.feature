Feature: Training management

  @component
  Scenario: Create training
    Given trainer "trainer1" and trainee "trainee1" exist
    When a training is created for trainer "trainer1", trainee "trainee1" with duration 60
    Then training creation should be successful
