package com.flc.model;

import java.util.List;

public class DaySchedule {
    private String day;
    private String date;
    private List<TimeSlot> timeSlots;

    public DaySchedule() {}

    public DaySchedule(String day, String date, List<TimeSlot> timeSlots) {
        this.day = day;
        this.date = date;
        this.timeSlots = timeSlots;
    }

    // Getters
    public String getDay() { return day; }
    public String getDate() { return date; }
    public List<TimeSlot> getTimeSlots() { return timeSlots; }

    // Setters
    public void setDay(String day) { this.day = day; }
    public void setDate(String date) { this.date = date; }
    public void setTimeSlots(List<TimeSlot> timeSlots) { this.timeSlots = timeSlots; }
}
