package com.gym.gymapp.service;

import com.gym.gymapp.dto.TrainingCreateRequest;
import com.gym.gymapp.dto.TrainingDto;
import com.gym.gymapp.entity.Trainee;
import com.gym.gymapp.entity.Trainer;
import com.gym.gymapp.entity.Training;
import com.gym.gymapp.entity.TrainingType;
import com.gym.gymapp.entity.User;
import com.gym.gymapp.repository.TraineeRepository;
import com.gym.gymapp.repository.TrainerRepository;
import com.gym.gymapp.repository.TrainingRepository;
import com.gym.gymapp.repository.TrainingTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @InjectMocks
    private TrainingService trainingService;

    private Trainee trainee;
    private Trainer trainer;
    private TrainingType trainingType;

    @BeforeEach
    void setUp() {
        // Trainee user
        User traineeUser = new User();
        traineeUser.setId(100L);
        traineeUser.setUsername("traineeUser");

        trainee = new Trainee();
        trainee.setId(1L);
        trainee.setUser(traineeUser);

        // Trainer user
        User trainerUser = new User();
        trainerUser.setId(200L);
        trainerUser.setUsername("trainerUser");

        trainer = new Trainer();
        trainer.setId(2L);
        trainer.setUser(trainerUser);
        trainer.setSpecialization("Spec");

        // Training type
        trainingType = new TrainingType();
        trainingType.setId(3L);
        trainingType.setTrainingTypeName("Cardio");
    }

    @Test
    void shouldCreateTrainingSuccessfully() {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeId(1L);
        request.setTrainerId(2L);
        request.setTrainingTypeId(3L);
        request.setTrainingName("Test Training");
        request.setTrainingDate(LocalDate.now().toString());
        request.setTrainingDuration(45);

        when(traineeRepository.findById(1L)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingTypeRepository.findById(3L)).thenReturn(Optional.of(trainingType));

        ArgumentCaptor<Training> captor = ArgumentCaptor.forClass(Training.class);
        when(trainingRepository.save(captor.capture())).thenAnswer(invocation -> {
            Training t = captor.getValue();
            t.setId(10L);
            return t;
        });

        TrainingDto dto = trainingService.create(request);

        assertNotNull(dto);
        assertEquals(10L, dto.getId());
        assertEquals(45, dto.getTrainingDuration());
        assertEquals("Cardio", dto.getTrainingType());
        assertEquals("trainerUser", dto.getTrainerUsername());
        assertEquals("traineeUser", dto.getTraineeUsername());
    }

    @Test
    void shouldThrowWhenTraineeNotFound() {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeId(999L);
        request.setTrainerId(2L);
        request.setTrainingTypeId(3L);
        request.setTrainingName("Test Training");
        request.setTrainingDate(LocalDate.now().toString());
        request.setTrainingDuration(30);

        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> trainingService.create(request));
        verifyNoInteractions(trainingRepository);
    }
}
