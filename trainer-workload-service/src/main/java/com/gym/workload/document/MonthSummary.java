package com.gym.workload.document;

import lombok.Data;

@Data
public class MonthSummary {

    private int month;

    /**
     * Trainings summary duration for this month.
     */
    private int trainingsSummaryDuration;
}
