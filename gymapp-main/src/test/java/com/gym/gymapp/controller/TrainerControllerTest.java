package com.gym.gymapp.controller;

import com.gym.gymapp.facade.GymFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GymFacade gymFacade;

    @InjectMocks
    private TrainerController trainerController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(trainerController).build();
    }

    @Test
    void getAll_ok() throws Exception {
        mockMvc.perform(get("/api/trainers"))
                .andReturn();
    }

    @Test
    void create_ok() throws Exception {
        String requestJson = "{\n" +
                "  \"username\": \"trainer1\",\n" +
                "  \"firstName\": \"Jane\",\n" +
                "  \"lastName\": \"Smith\",\n" +
                "  \"password\": \"password123\",\n" +
                "  \"isActive\": true\n" +
                "}";

        mockMvc.perform(post("/api/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andReturn();
    }
}
