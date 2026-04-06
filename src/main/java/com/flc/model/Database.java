package com.flc.model;

import java.util.ArrayList;
import java.util.List;

public class Database {
    private List<Booking> bookings = new ArrayList<>();
    private List<Slot> slots = new ArrayList<>();

    public Database() {}

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings != null ? bookings : new ArrayList<>();
    }

    public List<Slot> getSlots() {
        return slots;
    }

    public void setSlots(List<Slot> slots) {
        this.slots = slots != null ? slots : new ArrayList<>();
    }
}
