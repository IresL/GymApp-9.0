package com.gym.workload.service;

import com.gym.workload.document.MonthSummary;
import com.gym.workload.document.TrainerTrainingSummary;
import com.gym.workload.document.YearSummary;
import com.gym.workload.dto.TrainerWorkloadRequest;
import com.gym.workload.repository.TrainerTrainingSummaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerTrainingSummaryServiceTest {

    private TrainerTrainingSummaryRepository repository;
    private TrainerTrainingSummaryService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TrainerTrainingSummaryRepository.class);
        service = new TrainerTrainingSummaryService(repository);
    }

    @Test
    void shouldCreateNewSummaryWhenTrainerNotExists() {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("trainer1");
        request.setTrainerFirstName("John");
        request.setTrainerLastName("Doe");
        request.setActive(true);
        request.setTrainingDate(LocalDate.of(2025, 5, 10));
        request.setTrainingDuration(60);

        when(repository.findByTrainerUsername("trainer1")).thenReturn(Optional.<TrainerTrainingSummary>empty());

        service.process(request);

        ArgumentCaptor<TrainerTrainingSummary> captor = ArgumentCaptor.forClass(TrainerTrainingSummary.class);
        verify(repository).save(captor.capture());

        TrainerTrainingSummary saved = captor.getValue();
        assertEquals("trainer1", saved.getTrainerUsername());
        assertEquals("John", saved.getTrainerFirstName());
        assertEquals("Doe", saved.getTrainerLastName());
        assertTrue(saved.isTrainerStatus());

        assertNotNull(saved.getYears());
        assertEquals(1, saved.getYears().size());
        YearSummary yearSummary = saved.getYears().get(0);
        assertEquals(2025, yearSummary.getYear());
        assertNotNull(yearSummary.getMonths());
        assertEquals(1, yearSummary.getMonths().size());
        MonthSummary monthSummary = yearSummary.getMonths().get(0);
        assertEquals(5, monthSummary.getMonth());
        assertEquals(60, monthSummary.getTrainingsSummaryDuration());
    }

    @Test
    void shouldUpdateExistingSummaryWhenTrainerExists() {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername("trainer2");
        request.setTrainerFirstName("Jane");
        request.setTrainerLastName("Smith");
        request.setActive(true);
        request.setTrainingDate(LocalDate.of(2025, 6, 15));
        request.setTrainingDuration(30);

        TrainerTrainingSummary existing = new TrainerTrainingSummary();
        existing.setTrainerUsername("trainer2");
        existing.setTrainerFirstName("Old");
        existing.setTrainerLastName("Name");
        existing.setTrainerStatus(false);

        YearSummary ys = new YearSummary();
        ys.setYear(2025);
        MonthSummary ms = new MonthSummary();
        ms.setMonth(6);
        ms.setTrainingsSummaryDuration(90);
        List<MonthSummary> months = new ArrayList<MonthSummary>();
        months.add(ms);
        ys.setMonths(months);

        List<YearSummary> years = new ArrayList<YearSummary>();
        years.add(ys);
        existing.setYears(years);

        when(repository.findByTrainerUsername("trainer2")).thenReturn(Optional.of(existing));

        service.process(request);

        ArgumentCaptor<TrainerTrainingSummary> captor = ArgumentCaptor.forClass(TrainerTrainingSummary.class);
        verify(repository).save(captor.capture());

        TrainerTrainingSummary saved = captor.getValue();
        assertEquals("trainer2", saved.getTrainerUsername());
        assertEquals("Jane", saved.getTrainerFirstName());
        assertEquals("Smith", saved.getTrainerLastName());
        assertTrue(saved.isTrainerStatus());

        assertNotNull(saved.getYears());
        assertEquals(1, saved.getYears().size());
        YearSummary yearSummary = saved.getYears().get(0);
        assertEquals(2025, yearSummary.getYear());
        assertNotNull(yearSummary.getMonths());
        assertEquals(1, yearSummary.getMonths().size());
        MonthSummary monthSummary = yearSummary.getMonths().get(0);
        assertEquals(6, monthSummary.getMonth());
        assertEquals(120, monthSummary.getTrainingsSummaryDuration()); // 90 + 30
    }

    @Test
    void shouldThrowExceptionWhenUsernameBlank() {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest();
        request.setTrainerUsername(" ");
        request.setTrainingDate(LocalDate.now());
        request.setTrainingDuration(10);

        assertThrows(IllegalArgumentException.class, () -> service.process(request));
        verifyNoInteractions(repository);
    }
}
