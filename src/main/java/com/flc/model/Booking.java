package com.flc.model;

public class Booking {
    private String id;
    private String name;
    private String service;
    private String day;
    private String date;
    private String timeSlot;
    private String time;
    private String phone;
    private double price;
    private String status;
    private String notes;
    private Integer rating;

    public Booking() {}

    public Booking(String id, String name, String service,
                   String day, String date, String timeSlot, String time, String phone, double price, String status,
                   String notes) {
        this.id = id;
        this.name = name;
        this.service = service;
        this.day = day;
        this.date = date;
        this.timeSlot = timeSlot;
        this.time = time;
        this.phone = phone;
        this.price = price;
        this.status = status;
        this.notes = notes;
        this.rating = null;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getService() { return service; }
    public String getDay() { return day; }
    public String getDate() { return date; }
    public String getTimeSlot() { return timeSlot; }
    public String getTime() { return time; }
    public String getPhone() { return phone; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public Integer getRating() { return rating; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setService(String service) { this.service = service; }
    public void setDay(String day) { this.day = day; }
    public void setDate(String date) { this.date = date; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public void setTime(String time) { this.time = time; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPrice(double price) { this.price = price; }
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setRating(Integer rating) { this.rating = rating; }
}
