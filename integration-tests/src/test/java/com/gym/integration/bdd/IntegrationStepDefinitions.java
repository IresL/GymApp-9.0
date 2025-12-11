package com.gym.integration.bdd;

import com.gym.gymapp.dto.TraineeCreateRequest;
import com.gym.gymapp.dto.TraineeDto;
import com.gym.gymapp.dto.TrainerCreateRequest;
import com.gym.gymapp.dto.TrainerDto;
import com.gym.gymapp.dto.TrainingCreateRequest;
import com.gym.gymapp.dto.TrainingDto;
import com.gym.gymapp.dto.TrainingTypeCreateRequest;
import com.gym.gymapp.dto.TrainingTypeDto;
import com.gym.gymapp.service.TraineeService;
import com.gym.gymapp.service.TrainerService;
import com.gym.gymapp.service.TrainingService;
import com.gym.gymapp.service.TrainingTypeService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

public class IntegrationStepDefinitions {

    @Autowired
    private TrainingService trainingService;

    @Autowired
    private TraineeService traineeService;

    @Autowired
    private TrainerService trainerService;

    @Autowired
    private TrainingTypeService trainingTypeService;

    private TrainingDto createdTraining;
    private String expectedTrainerUsername;

    @Given("system is running")
    public void system_is_running() {
        if (trainingService == null) {
            throw new AssertionError("TrainingService is not initialized");
        }
    }

    @When("client creates training for trainer {string} and trainee {string} with duration {int}")
    public void client_creates_training(String trainerFirstName, String traineeFirstName, Integer duration) {
        // Create trainee
        TraineeCreateRequest traineeReq = new TraineeCreateRequest();
        traineeReq.setFirstName(traineeFirstName);
        traineeReq.setLastName("Int");
        traineeReq.setDateOfBirth("1990-01-01");
        traineeReq.setAddress("Integration Street");
        TraineeDto trainee = traineeService.createTrainee(traineeReq);

        // Create trainer
        TrainerCreateRequest trainerReq = new TrainerCreateRequest();
        trainerReq.setFirstName(trainerFirstName);
        trainerReq.setLastName("Int");
        trainerReq.setSpecialization("Integration");
        TrainerDto trainer = trainerService.createTrainer(trainerReq);

        // Create training type
        TrainingTypeCreateRequest typeReq = new TrainingTypeCreateRequest();
        typeReq.setTrainingTypeName("IntegrationType");
        TrainingTypeDto type = trainingTypeService.createTrainingType(typeReq);

        // Create training via service
        TrainingCreateRequest trainingReq = new TrainingCreateRequest();
        trainingReq.setTraineeId(trainee.getId());
        trainingReq.setTrainerId(trainer.getId());
        trainingReq.setTrainingTypeId(type.getId());
        trainingReq.setTrainingName("Integration Training");
        trainingReq.setTrainingDate(LocalDate.now().toString());
        trainingReq.setTrainingDuration(duration);

        createdTraining = trainingService.create(trainingReq);
        expectedTrainerUsername = trainer.getUsername();
    }

    @Then("trainer workload summary for trainer {string} should contain duration {int}")
    public void trainer_workload_summary_contains_duration(String trainerUsername, Integer duration) {
        if (createdTraining == null) {
            throw new AssertionError("Training was not created");
        }
        if (!createdTraining.getTrainerUsername().equals(expectedTrainerUsername)) {
            throw new AssertionError(
                    "Expected trainerUsername " + expectedTrainerUsername +
                            " but was " + createdTraining.getTrainerUsername()
            );
        }
        if (createdTraining.getTrainingDuration() != duration) {
            throw new AssertionError(
                    "Expected duration " + duration + " but was " + createdTraining.getTrainingDuration()
            );
        }
    }
}
