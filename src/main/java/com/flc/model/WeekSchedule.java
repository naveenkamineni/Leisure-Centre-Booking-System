package com.flc.model;

import java.util.List;

public class WeekSchedule {
    private String week;
    private List<DaySchedule> days;

    public WeekSchedule() {}

    public WeekSchedule(String week, List<DaySchedule> days) {
        this.week = week;
        this.days = days;
    }

    // Getters
    public String getWeek() { return week; }
    public List<DaySchedule> getDays() { return days; }

    // Setters
    public void setWeek(String week) { this.week = week; }
    public void setDays(List<DaySchedule> days) { this.days = days; }
}
