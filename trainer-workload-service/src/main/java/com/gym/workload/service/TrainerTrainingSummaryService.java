package com.gym.workload.service;

import com.gym.workload.document.MonthSummary;
import com.gym.workload.document.TrainerTrainingSummary;
import com.gym.workload.document.YearSummary;
import com.gym.workload.dto.TrainerWorkloadRequest;
import com.gym.workload.repository.TrainerTrainingSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrainerTrainingSummaryService {

    private static final Logger log = LoggerFactory.getLogger(TrainerTrainingSummaryService.class);

    private final TrainerTrainingSummaryRepository repository;

    /**
     * Process incoming workload event and update MongoDB trainer summary.
     *
     * @param request workload request containing trainer and training information
     */
    @Transactional
    public void process(TrainerWorkloadRequest request) {
        validateRequest(request);

        LocalDate trainingDate = request.getTrainingDate();
        int year = trainingDate.getYear();
        int month = trainingDate.getMonthValue();
        int trainingDuration = request.getTrainingDuration();

        String username = request.getTrainerUsername();
        String txId = MDC.get("transactionId");

        log.info("txId={} Processing trainer summary event for trainer={}, date={}, duration={}",
                txId, username, trainingDate, trainingDuration);

        Optional<TrainerTrainingSummary> existingOpt = repository.findByTrainerUsername(username);

        TrainerTrainingSummary summary;
        if (!existingOpt.isPresent()) {
            log.info("txId={} Trainer document not found, creating new summary for username={}", txId, username);
            summary = createNewSummary(request, year, month, trainingDuration);
        } else {
            summary = existingOpt.get();
            updateExistingSummary(summary, request, year, month, trainingDuration);
        }

        repository.save(summary);
        log.info("txId={} Trainer summary stored successfully for username={}", txId, username);
    }

    private void validateRequest(TrainerWorkloadRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("TrainerWorkloadRequest must not be null");
        }
        if (request.getTrainerUsername() == null || request.getTrainerUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Trainer username must not be null or blank");
        }
        if (request.getTrainingDate() == null) {
            throw new IllegalArgumentException("Training date must not be null");
        }
        if (request.getTrainingDuration() < 0) {
            throw new IllegalArgumentException("Training duration must be non-negative");
        }
    }

    private TrainerTrainingSummary createNewSummary(TrainerWorkloadRequest request,
                                                    int year,
                                                    int month,
                                                    int trainingDuration) {
        TrainerTrainingSummary summary = new TrainerTrainingSummary();
        summary.setTrainerUsername(request.getTrainerUsername());
        summary.setTrainerFirstName(request.getTrainerFirstName());
        summary.setTrainerLastName(request.getTrainerLastName());
        summary.setTrainerStatus(request.isActive());

        YearSummary yearSummary = new YearSummary();
        yearSummary.setYear(year);

        MonthSummary monthSummary = new MonthSummary();
        monthSummary.setMonth(month);
        monthSummary.setTrainingsSummaryDuration(trainingDuration);

        List<MonthSummary> months = new ArrayList<MonthSummary>();
        months.add(monthSummary);
        yearSummary.setMonths(months);

        List<YearSummary> years = new ArrayList<YearSummary>();
        years.add(yearSummary);
        summary.setYears(years);

        return summary;
    }

    private void updateExistingSummary(TrainerTrainingSummary summary,
                                       TrainerWorkloadRequest request,
                                       int year,
                                       int month,
                                       int trainingDuration) {

        // Always keep latest basic trainer info & status
        summary.setTrainerFirstName(request.getTrainerFirstName());
        summary.setTrainerLastName(request.getTrainerLastName());
        summary.setTrainerStatus(request.isActive());

        YearSummary yearSummary = findOrCreateYear(summary, year);
        MonthSummary monthSummary = findOrCreateMonth(yearSummary, month);

        int existingDuration = monthSummary.getTrainingsSummaryDuration();
        int newDuration = existingDuration + trainingDuration;
        monthSummary.setTrainingsSummaryDuration(newDuration);

        String txId = MDC.get("transactionId");
        log.info("txId={} Updated monthly summary for trainer={}, year={}, month={}, oldDuration={}, increment={}, newDuration={}",
                txId,
                summary.getTrainerUsername(),
                year,
                month,
                existingDuration,
                trainingDuration,
                newDuration);
    }

    private YearSummary findOrCreateYear(TrainerTrainingSummary summary, int year) {
        List<YearSummary> years = summary.getYears();
        if (years == null) {
            years = new ArrayList<YearSummary>();
            summary.setYears(years);
        }

        for (YearSummary ys : years) {
            if (ys.getYear() == year) {
                return ys;
            }
        }

        YearSummary newYear = new YearSummary();
        newYear.setYear(year);
        newYear.setMonths(new ArrayList<MonthSummary>());
        years.add(newYear);

        return newYear;
    }

    private MonthSummary findOrCreateMonth(YearSummary yearSummary, int month) {
        List<MonthSummary> months = yearSummary.getMonths();
        if (months == null) {
            months = new ArrayList<MonthSummary>();
            yearSummary.setMonths(months);
        }

        for (MonthSummary ms : months) {
            if (ms.getMonth() == month) {
                return ms;
            }
        }

        MonthSummary newMonth = new MonthSummary();
        newMonth.setMonth(month);
        newMonth.setTrainingsSummaryDuration(0);
        months.add(newMonth);

        return newMonth;
    }
}
