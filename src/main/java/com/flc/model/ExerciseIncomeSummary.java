package com.flc.model;

public class ExerciseIncomeSummary {
    private String exercise;
    private double totalIncome;
    private int totalBookings;

    public ExerciseIncomeSummary() {}

    public ExerciseIncomeSummary(String exercise, double totalIncome, int totalBookings) {
        this.exercise = exercise;
        this.totalIncome = totalIncome;
        this.totalBookings = totalBookings;
    }

    // Getters and Setters
    public String getExercise() { return exercise; }
    public void setExercise(String exercise) { this.exercise = exercise; }

    public double getTotalIncome() { return totalIncome; }
    public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }

    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int totalBookings) { this.totalBookings = totalBookings; }
}
