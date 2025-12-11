package com.gym.gymapp.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public class AuthStepDefinitions {

    @Autowired
    private TestRestTemplate restTemplate;

    private ResponseEntity<String> response;

    @Given("existing user with username {string} and password {string}")
    public void existing_user_with_username_and_password(String username, String password) {
        // ვთვლით, რომ მომხმარებელი უკვე არსებობს (preloaded data / testdata)
    }

    @When("client sends login request with username {string} and password {string}")
    public void client_sends_login_request_with_username_and_password(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        response = restTemplate.postForEntity("/api/auth/login", entity, String.class);
    }

    @Then("login response status should be {int}")
    public void login_response_status_should_be(Integer status) {
        if (response == null) {
            throw new AssertionError("Response is null");
        }
        if (response.getStatusCodeValue() != status) {
            throw new AssertionError(
                    "Expected HTTP " + status + " but was " + response.getStatusCodeValue()
            );
        }
    }
}
