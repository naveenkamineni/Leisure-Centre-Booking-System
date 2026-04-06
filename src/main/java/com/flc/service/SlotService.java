package com.flc.service;

import com.flc.model.Slot;
import com.flc.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SlotService {

    @Autowired
    private DatabaseService databaseService;

    private static final int MAX_CAPACITY = 4;

    public Slot getSlot(String date, String timeSlot, String service) {
        List<Slot> slots = getAllSlots();
        Optional<Slot> slot = slots.stream()
                .filter(s -> s.getDate().equals(date) && 
                            s.getTimeSlot().equals(timeSlot) && 
                            s.getService().equals(service))
                .findFirst();
        
        if (slot.isPresent()) {
            return slot.get();
        }
        
        // Create new slot if not exists
        Slot newSlot = new Slot(date, timeSlot, service, 0, MAX_CAPACITY);
        slots.add(newSlot);
        saveSlots(slots);
        return newSlot;
    }

    public List<Slot> getAllSlots() {
        var database = databaseService.loadDatabase();
        var slots = database.getSlots();
        return slots != null ? slots : new ArrayList<>();
    }

    public List<Slot> getSlotsByDate(String date) {
        List<Slot> slots = getAllSlots();
        return slots.stream()
                .filter(s -> s.getDate().equals(date))
                .toList();
    }

    public List<Slot> getSlotsByService(String service) {
        List<Slot> slots = getAllSlots();
        return slots.stream()
                .filter(s -> s.getService().equalsIgnoreCase(service))
                .toList();
    }

    public boolean updateSlot(String date, String timeSlot, String service, int bookedCount) {
        List<Slot> slots = getAllSlots();
        
        for (Slot slot : slots) {
            if (slot.getDate().equals(date) && 
                slot.getTimeSlot().equals(timeSlot) && 
                slot.getService().equals(service)) {
                slot.setBookedCount(bookedCount);
                slot.setAvailability(MAX_CAPACITY - bookedCount);
                saveSlots(slots);
                return true;
            }
        }
        
        // Create new slot if not exists
        Slot newSlot = new Slot(date, timeSlot, service, bookedCount, MAX_CAPACITY);
        slots.add(newSlot);
        saveSlots(slots);
        return true;
    }

    public boolean incrementSlotBooking(String date, String timeSlot, String service) {
        Slot slot = getSlot(date, timeSlot, service);
        if (slot.getAvailability() > 0) {
            return updateSlot(date, timeSlot, service, slot.getBookedCount() + 1);
        }
        return false;
    }

    public boolean decrementSlotBooking(String date, String timeSlot, String service) {
        Slot slot = getSlot(date, timeSlot, service);
        if (slot.getBookedCount() > 0) {
            return updateSlot(date, timeSlot, service, slot.getBookedCount() - 1);
        }
        return false;
    }

    public int getAvailableSlots(String date, String timeSlot, String service) {
        Slot slot = getSlot(date, timeSlot, service);
        return slot.getAvailability();
    }

    public int getBookedSlots(String date, String timeSlot, String service) {
        Slot slot = getSlot(date, timeSlot, service);
        return slot.getBookedCount();
    }

    public boolean isSlotAvailable(String date, String timeSlot, String service) {
        Slot slot = getSlot(date, timeSlot, service);
        return slot.getAvailability() > 0;
    }

    public void deleteSlot(String date, String timeSlot, String service) {
        List<Slot> slots = getAllSlots();
        slots.removeIf(s -> s.getDate().equals(date) && 
                            s.getTimeSlot().equals(timeSlot) && 
                            s.getService().equals(service));
        saveSlots(slots);
    }

    private void saveSlots(List<Slot> slots) {
        var database = databaseService.loadDatabase();
        database.setSlots(slots != null ? slots : new ArrayList<>());
        databaseService.saveDatabase(database);
    }
}
