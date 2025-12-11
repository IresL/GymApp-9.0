package com.gym.workload.document;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class YearSummary {

    private int year;

    /**
     * Monthly summaries for the given year.
     */
    private List<MonthSummary> months = new ArrayList<>();
}
