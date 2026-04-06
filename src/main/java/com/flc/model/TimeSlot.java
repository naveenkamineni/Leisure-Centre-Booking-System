package com.flc.model;

public class TimeSlot {
    private String time;
    private String exercise;
    private int bookings;
    private int maxCapacity;
    private int availability;

    public TimeSlot() {}

    public TimeSlot(String time, String exercise, int bookings, int maxCapacity, int availability) {
        this.time = time;
        this.exercise = exercise;
        this.bookings = bookings;
        this.maxCapacity = maxCapacity;
        this.availability = availability;
    }

    // Getters
    public String getTime() { return time; }
    public String getExercise() { return exercise; }
    public int getBookings() { return bookings; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getAvailability() { return availability; }

    // Setters
    public void setTime(String time) { this.time = time; }
    public void setExercise(String exercise) { this.exercise = exercise; }
    public void setBookings(int bookings) { this.bookings = bookings; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public void setAvailability(int availability) { this.availability = availability; }
}
