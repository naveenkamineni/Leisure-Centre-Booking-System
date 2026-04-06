package com.flc.model;

import java.util.List;

public class DayReport {
    private String date;
    private String day;
    private List<TimeSlotReport> timeSlots;

    public DayReport() {}

    public DayReport(String date, String day, List<TimeSlotReport> timeSlots) {
        this.date = date;
        this.day = day;
        this.timeSlots = timeSlots;
    }

    // Getters and Setters
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public List<TimeSlotReport> getTimeSlots() { return timeSlots; }
    public void setTimeSlots(List<TimeSlotReport> timeSlots) { this.timeSlots = timeSlots; }
}
