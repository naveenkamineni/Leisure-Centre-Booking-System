package com.flc.model;

public class TimeSlotReport {
    private String time;
    private String exercise;
    private int bookings;
    private double income;
    private Double averageRating;

    public TimeSlotReport() {}

    public TimeSlotReport(String time, String exercise, int bookings, double income, Double averageRating) {
        this.time = time;
        this.exercise = exercise;
        this.bookings = bookings;
        this.income = income;
        this.averageRating = averageRating;
    }

    // Getters and Setters
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getExercise() { return exercise; }
    public void setExercise(String exercise) { this.exercise = exercise; }

    public int getBookings() { return bookings; }
    public void setBookings(int bookings) { this.bookings = bookings; }

    public double getIncome() { return income; }
    public void setIncome(double income) { this.income = income; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
}
