package com.gym.workload.bdd;

import com.gym.workload.document.MonthSummary;
import com.gym.workload.document.TrainerTrainingSummary;
import com.gym.workload.document.YearSummary;
import com.gym.workload.dto.TrainerWorkloadRequest;
import com.gym.workload.repository.TrainerTrainingSummaryRepository;
import com.gym.workload.service.TrainerTrainingSummaryService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Optional;

public class WorkloadStepDefinitions {

    @Autowired
    private TrainerTrainingSummaryService summaryService;

    @Autowired
    private TrainerTrainingSummaryRepository repository;

    private TrainerTrainingSummary latestSummary;

    @Given("trainer summary exists for username {string}")
    public void trainer_summary_exists(String username) {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername(username);
        request.setTrainerFirstName("BDD");
        request.setTrainerLastName("Trainer");
        request.setActive(true);
        request.setTrainingDate(LocalDate.of(2025, 5, 10));
        request.setTrainingDuration(60);

        summaryService.process(request);
    }

    @When("workload is requested for username {string}")
    public void workload_is_requested(String username) {
        Optional<TrainerTrainingSummary> opt = repository.findByTrainerUsername(username);
        if (opt.isEmpty()) {
            throw new AssertionError("Summary not found for username: " + username);
        }
        latestSummary = opt.get();
    }

    @Then("response should contain monthly summary for year {int} and month {int}")
    public void response_should_contain_summary(Integer year, Integer month) {
        if (latestSummary == null) {
            throw new AssertionError("Latest summary not loaded");
        }

        YearSummary yearSummary = latestSummary.getYears().stream()
                .filter(y -> y.getYear() == year)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Year summary not found for year " + year));

        MonthSummary monthSummary = yearSummary.getMonths().stream()
                .filter(m -> m.getMonth() == month)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Month summary not found for month " + month));

        if (monthSummary.getTrainingsSummaryDuration() <= 0) {
            throw new AssertionError("Expected positive duration but was " + monthSummary.getTrainingsSummaryDuration());
        }
    }
}
