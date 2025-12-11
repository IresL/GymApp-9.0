Feature: Trainer workload summary

  @component
  Scenario: Get trainer monthly summary
    Given trainer summary exists for username "trainer1"
    When workload is requested for username "trainer1"
    Then response should contain monthly summary for year 2025 and month 5
