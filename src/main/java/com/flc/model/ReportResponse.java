package com.flc.model;

import java.util.List;

public class ReportResponse {
    private List<DayReport> dailyReports;
    private ExerciseIncomeSummary highestIncomeExercise;

    public ReportResponse() {}

    public ReportResponse(List<DayReport> dailyReports, ExerciseIncomeSummary highestIncomeExercise) {
        this.dailyReports = dailyReports;
        this.highestIncomeExercise = highestIncomeExercise;
    }

    // Getters and Setters
    public List<DayReport> getDailyReports() { return dailyReports; }
    public void setDailyReports(List<DayReport> dailyReports) { this.dailyReports = dailyReports; }

    public ExerciseIncomeSummary getHighestIncomeExercise() { return highestIncomeExercise; }
    public void setHighestIncomeExercise(ExerciseIncomeSummary highestIncomeExercise) { 
        this.highestIncomeExercise = highestIncomeExercise; 
    }
}
