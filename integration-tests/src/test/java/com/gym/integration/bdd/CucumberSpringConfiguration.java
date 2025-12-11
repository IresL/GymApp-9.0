package com.gym.integration.bdd;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import com.gym.gymapp.GymApplication;

@CucumberContextConfiguration
@SpringBootTest(classes = GymApplication.class)
public class CucumberSpringConfiguration {
}
