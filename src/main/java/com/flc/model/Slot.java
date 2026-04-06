package com.flc.model;

public class Slot {
    private String date;
    private String timeSlot;
    private String service;
    private int bookedCount;
    private int maxCapacity;
    private int availability;
    private String createdAt;
    private String updatedAt;

    public Slot() {}

    public Slot(String date, String timeSlot, String service, int bookedCount, int maxCapacity) {
        this.date = date;
        this.timeSlot = timeSlot;
        this.service = service;
        this.bookedCount = bookedCount;
        this.maxCapacity = maxCapacity;
        this.availability = maxCapacity - bookedCount;
        this.createdAt = System.currentTimeMillis() + "";
        this.updatedAt = this.createdAt;
    }

    // Getters and Setters
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public int getBookedCount() { return bookedCount; }
    public void setBookedCount(int bookedCount) { 
        this.bookedCount = bookedCount;
        this.availability = maxCapacity - bookedCount;
        this.updatedAt = System.currentTimeMillis() + "";
    }

    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

    public int getAvailability() { return availability; }
    public void setAvailability(int availability) { 
        this.availability = availability;
        this.updatedAt = System.currentTimeMillis() + "";
    }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Slot{" +
                "date='" + date + '\'' +
                ", timeSlot='" + timeSlot + '\'' +
                ", service='" + service + '\'' +
                ", bookedCount=" + bookedCount +
                ", maxCapacity=" + maxCapacity +
                ", availability=" + availability +
                '}';
    }
}
