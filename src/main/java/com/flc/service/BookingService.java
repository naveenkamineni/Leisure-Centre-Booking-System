package com.flc.service;

import com.flc.model.Booking;
import com.flc.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private SlotService slotService;

    @Autowired
    private DatabaseService databaseService;

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_CAPACITY = 4;

    public Booking createBooking(Booking booking) {
        
        // Check if person already has a booking for this specific date and time
        List<Booking> existingBookings = getAllBookings();
        boolean isDuplicate = existingBookings.stream()
                .anyMatch(b -> b.getName().equalsIgnoreCase(booking.getName()) && 
                             b.getDate().equals(booking.getDate()) && 
                             b.getTimeSlot().equals(booking.getTimeSlot()) &&
                             b.getStatus().equals("CONFIRMED"));
        
        if (isDuplicate) {
            throw new IllegalArgumentException("You already have a booking for " + booking.getDate() + " " + booking.getTimeSlot() + ". You cannot book the same time slot twice.");
        }

        // Check slot availability
        int bookingCount = getBookingCountForSlot(booking.getDate(), booking.getTimeSlot(), booking.getService());
        if (bookingCount >= MAX_CAPACITY) {
            throw new IllegalArgumentException("This time slot is fully booked. No availability for " + booking.getDate() + " " + booking.getTimeSlot());
        }
        
        if (booking.getPhone() == null || booking.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number is required to create a booking.");
        }

        // Generate unique ID
        booking.setId(UUID.randomUUID().toString());
        booking.setStatus("CONFIRMED");
        booking.setPhone(normalizePhoneNumber(booking.getPhone()));

        // Set booking timestamp (when the booking was made) - DO NOT overwrite the lesson date!
        if (booking.getTime() == null) {
            booking.setTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
        
        existingBookings.add(booking);
        saveBookings(existingBookings);
        
        // Update slot with new booking count
        int newBookingCount = getBookingCountForSlot(booking.getDate(), booking.getTimeSlot(), booking.getService());
        slotService.updateSlot(booking.getDate(), booking.getTimeSlot(), booking.getService(), newBookingCount);
        
        return booking;
    }

    public List<Booking> getAllBookings() {
        var database = databaseService.loadDatabase();
        return new ArrayList<>(database.getBookings());
    }

    public Booking getBookingById(String id) {
        return getAllBookings().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Booking> getBookingsByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return new ArrayList<>();
        }
        String normalizedSearch = normalizePhoneNumber(phone);
        return getAllBookings().stream()
                .filter(b -> normalizePhoneNumber(b.getPhone()).equals(normalizedSearch))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByDay(String day) {
        return getAllBookings().stream()
                .filter(b -> b.getDay().equals(day) && b.getStatus().equals("CONFIRMED"))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByService(String service) {
        return getAllBookings().stream()
                .filter(b -> b.getService().equalsIgnoreCase(service) && b.getStatus().equals("CONFIRMED"))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByPerson(String name) {
        return getAllBookings().stream()
                .filter(b -> b.getName().equalsIgnoreCase(name) && b.getStatus().equals("CONFIRMED"))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByDate(String date) {
        return getAllBookings().stream()
                .filter(b -> b.getDate().equals(date) && b.getStatus().equals("CONFIRMED"))
                .collect(Collectors.toList());
    }

    public int getBookingCountForSlot(String date, String timeSlot, String service) {
        List<Booking> allBookings = getAllBookings();
        int count = (int) allBookings.stream()
                .filter(b -> b.getDate().equals(date) && 
                           b.getTimeSlot().equals(timeSlot) && 
                           b.getService().equals(service) &&
                           b.getStatus().equals("CONFIRMED"))
                .count();
        
        // Debug logging
        System.out.println("getBookingCountForSlot - Date: " + date + ", TimeSlot: " + timeSlot + 
                ", Service: " + service + ", Count: " + count);
        System.out.println("Total bookings in system: " + allBookings.size());
        
        return count;
    }

    public int getAvailableSlotsForService(String date, String timeSlot, String service) {
        int bookingCount = getBookingCountForSlot(date, timeSlot, service);
        return MAX_CAPACITY - bookingCount;
    }

    public boolean updateBooking(String id, Booking updatedBooking) {
        List<Booking> bookings = getAllBookings();
        
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getId().equals(id)) {
                Booking oldBooking = bookings.get(i);
                updatedBooking.setId(id);
                updatedBooking.setTime(bookings.get(i).getTime());
                updatedBooking.setPhone(normalizePhoneNumber(updatedBooking.getPhone()));
                bookings.set(i, updatedBooking);
                saveBookings(bookings);
                
                // Update slot counts for old and new slot if necessary
                if (oldBooking.getStatus().equals("CONFIRMED")) {
                    int oldSlotCount = getBookingCountForSlot(oldBooking.getDate(), oldBooking.getTimeSlot(), oldBooking.getService());
                    slotService.updateSlot(oldBooking.getDate(), oldBooking.getTimeSlot(), oldBooking.getService(), oldSlotCount);
                }
                if (updatedBooking.getStatus().equals("CONFIRMED")) {
                    int newSlotCount = getBookingCountForSlot(updatedBooking.getDate(), updatedBooking.getTimeSlot(), updatedBooking.getService());
                    slotService.updateSlot(updatedBooking.getDate(), updatedBooking.getTimeSlot(), updatedBooking.getService(), newSlotCount);
                }
                return true;
            }
        }
        return false;
    }

    public boolean cancelBooking(String id) {
        List<Booking> bookings = getAllBookings();
        
        for (Booking booking : bookings) {
            if (booking.getId().equals(id)) {
                booking.setStatus("CANCELLED");
                saveBookings(bookings);
                
                // Update slot - decrement booking count
                int newBookingCount = getBookingCountForSlot(booking.getDate(), booking.getTimeSlot(), booking.getService());
                slotService.updateSlot(booking.getDate(), booking.getTimeSlot(), booking.getService(), newBookingCount);
                
                return true;
            }
        }
        return false;
    }

    public boolean deleteBooking(String id) {
        List<Booking> bookings = getAllBookings();
        Booking bookingToDelete = bookings.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        boolean removed = bookings.removeIf(b -> b.getId().equals(id));
        
        if (removed) {
            saveBookings(bookings);
            
            // Update slot - decrement booking count
            if (bookingToDelete != null) {
                int newBookingCount = getBookingCountForSlot(bookingToDelete.getDate(), bookingToDelete.getTimeSlot(), bookingToDelete.getService());
                slotService.updateSlot(bookingToDelete.getDate(), bookingToDelete.getTimeSlot(), bookingToDelete.getService(), newBookingCount);
            }
            
            return true;
        }
        return removed;
    }

    public boolean addRatingToBooking(String id, Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        List<Booking> bookings = getAllBookings();
        
        for (Booking booking : bookings) {
            if (booking.getId().equals(id)) {
                booking.setRating(rating);
                saveBookings(bookings);
                return true;
            }
        }
        return false;
    }

    public boolean rescheduleBooking(String id, String newDate, String newTimeSlot, String newService) {
        List<Booking> bookings = getAllBookings();
        
        for (Booking booking : bookings) {
            if (booking.getId().equals(id)) {
                // Check if person already has a booking for this new date and time
                boolean isDuplicate = bookings.stream()
                        .anyMatch(b -> !b.getId().equals(id) &&
                                     b.getName().equalsIgnoreCase(booking.getName()) && 
                                     b.getDate().equals(newDate) && 
                                     b.getTimeSlot().equals(newTimeSlot) &&
                                     b.getStatus().equals("CONFIRMED"));
                
                if (isDuplicate) {
                    throw new IllegalArgumentException("You already have a booking for " + newDate + " " + newTimeSlot);
                }

                // Check if new slot has availability
                int newSlotBookingCount = getBookingCountForSlot(newDate, newTimeSlot, newService);
                if (newSlotBookingCount >= MAX_CAPACITY) {
                    throw new IllegalArgumentException("This time slot is fully booked. No availability for " + newDate + " " + newTimeSlot);
                }
                
                // Store old slot info for cleanup
                String oldDate = booking.getDate();
                String oldTimeSlot = booking.getTimeSlot();
                String oldService = booking.getService();
                
                // Update booking
                booking.setDate(newDate);
                booking.setTimeSlot(newTimeSlot);
                booking.setService(newService);
                booking.setDay(getDayNameFromDate(newDate));
                
                saveBookings(bookings);
                
                // Update slots
                // Decrement old slot
                int oldSlotBookingCount = getBookingCountForSlot(oldDate, oldTimeSlot, oldService);
                slotService.updateSlot(oldDate, oldTimeSlot, oldService, oldSlotBookingCount);
                
                // Increment new slot
                int updatedNewSlotBookingCount = getBookingCountForSlot(newDate, newTimeSlot, newService);
                slotService.updateSlot(newDate, newTimeSlot, newService, updatedNewSlotBookingCount);
                
                // Update schedule
                return true;
            }
        }
        return false;
    }

    private String getDayNameFromDate(String dateStr) {
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(dateStr, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return date.getDayOfWeek().toString();
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private void saveBookings(List<Booking> bookings) {
        var database = databaseService.loadDatabase();
        database.setBookings(bookings != null ? bookings : new ArrayList<>());
        databaseService.saveDatabase(database);
    }

    private String normalizePhoneNumber(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("[^0-9]", "").trim();
    }

}
