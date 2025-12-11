package com.gym.gymapp.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class TrainingStepDefinitions {

    @Autowired
    private TestRestTemplate restTemplate;

    private Long traineeId;
    private Long trainerId;
    private Long trainingTypeId;
    private ResponseEntity<Map> trainingResponse;
    private int expectedDuration;

    @Given("trainer {string} and trainee {string} exist")
    public void trainer_and_trainee_exist(String trainerFirstName, String traineeFirstName) {
        String authHeader = loginAsAdmin();

        // Common headers with JWT
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, authHeader);

        // Create trainee
        Map<String, Object> traineeReq = new HashMap<>();
        traineeReq.put("firstName", traineeFirstName);
        traineeReq.put("lastName", "BDD");
        traineeReq.put("dateOfBirth", "1990-01-01");
        traineeReq.put("address", "BDD Street");

        HttpEntity<Map<String, Object>> traineeEntity = new HttpEntity<>(traineeReq, headers);
        ResponseEntity<Map> traineeResp = restTemplate.postForEntity("/api/trainees", traineeEntity, Map.class);
        if (!traineeResp.getStatusCode().is2xxSuccessful() || traineeResp.getBody() == null) {
            throw new AssertionError("Failed to create trainee, status=" + traineeResp.getStatusCode());
        }
        traineeId = ((Number) traineeResp.getBody().get("id")).longValue();

        // Create trainer
        Map<String, Object> trainerReq = new HashMap<>();
        trainerReq.put("firstName", trainerFirstName);
        trainerReq.put("lastName", "BDD");
        trainerReq.put("specialization", "BDD Spec");

        HttpEntity<Map<String, Object>> trainerEntity = new HttpEntity<>(trainerReq, headers);
        ResponseEntity<Map> trainerResp = restTemplate.postForEntity("/api/trainers", trainerEntity, Map.class);
        if (!trainerResp.getStatusCode().is2xxSuccessful() || trainerResp.getBody() == null) {
            throw new AssertionError("Failed to create trainer, status=" + trainerResp.getStatusCode());
        }
        trainerId = ((Number) trainerResp.getBody().get("id")).longValue();

        // Create training type (secured endpoint)
        Map<String, Object> typeReq = new HashMap<>();
        typeReq.put("trainingTypeName", "BDD Type");

        HttpEntity<Map<String, Object>> typeEntity = new HttpEntity<>(typeReq, headers);
        ResponseEntity<Map> typeResp = restTemplate.postForEntity("/api/training-types", typeEntity, Map.class);
        if (!typeResp.getStatusCode().is2xxSuccessful() || typeResp.getBody() == null) {
            throw new AssertionError("Failed to create training type, status=" + typeResp.getStatusCode());
        }
        trainingTypeId = ((Number) typeResp.getBody().get("id")).longValue();
    }

    @When("a training is created for trainer {string}, trainee {string} with duration {int}")
    public void training_is_created(String trainer, String trainee, Integer duration) {
        expectedDuration = duration;

        String authHeader = loginAsAdmin();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, authHeader);

        Map<String, Object> trainingReq = new HashMap<>();
        trainingReq.put("traineeId", traineeId);
        trainingReq.put("trainerId", trainerId);
        trainingReq.put("trainingName", "BDD training");
        trainingReq.put("trainingTypeId", trainingTypeId);
        trainingReq.put("trainingDate", LocalDate.now().toString());
        trainingReq.put("trainingDuration", duration);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(trainingReq, headers);
        trainingResponse = restTemplate.postForEntity("/api/trainings", entity, Map.class);
    }

    @Then("training creation should be successful")
    public void training_creation_successful() {
        if (trainingResponse == null) {
            throw new AssertionError("Training response is null");
        }
        if (!trainingResponse.getStatusCode().is2xxSuccessful()) {
            throw new AssertionError("Expected 2xx status but was " + trainingResponse.getStatusCode());
        }
        Map body = trainingResponse.getBody();
        if (body == null) {
            throw new AssertionError("Training response body is null");
        }
        Object durationObj = body.get("trainingDuration");
        if (!(durationObj instanceof Number)) {
            throw new AssertionError("trainingDuration is not numeric: " + durationObj);
        }
        int actualDuration = ((Number) durationObj).intValue();
        if (actualDuration != expectedDuration) {
            throw new AssertionError("Expected duration " + expectedDuration + " but was " + actualDuration);
        }
    }

    private String loginAsAdmin() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = "{\"username\":\"admin\",\"password\":\"admin\"}";
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity("/api/auth/login", entity, Map.class);
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new AssertionError("Admin login failed, status=" + response.getStatusCode());
        }
        Object tokenObj = response.getBody().get("token");
        if (!(tokenObj instanceof String)) {
            throw new AssertionError("Token not found in login response");
        }
        return "Bearer " + tokenObj;
    }
}
