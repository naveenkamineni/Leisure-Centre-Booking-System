package com.flc.controller;

import com.flc.model.ApiResponse;
import com.flc.model.Booking;
import com.flc.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Booking>> createBooking(@RequestBody Booking booking) {
        try {
            Booking createdBooking = bookingService.createBooking(booking);
            return ResponseEntity.ok(new ApiResponse<>(true, "Booking created successfully", createdBooking));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Invalid booking: " + e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error creating booking", e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Booking>>> getAllBookings() {
        try {
            List<Booking> bookings = bookingService.getAllBookings();
            return ResponseEntity.ok(new ApiResponse<>(true, "Bookings retrieved successfully", bookings));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving bookings", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Booking>> getBookingById(@PathVariable String id) {
        try {
            Booking booking = bookingService.getBookingById(id);
            if (booking != null) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Booking retrieved successfully", booking));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Booking not found", (Booking) null));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving booking", e.getMessage()));
        }
    }

    @GetMapping("/day/{day}")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookingsByDay(@PathVariable String day) {
        try {
            List<Booking> bookings = bookingService.getBookingsByDay(day);
            return ResponseEntity.ok(new ApiResponse<>(true, "Bookings retrieved successfully", bookings));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving bookings", e.getMessage()));
        }
    }

    @GetMapping("/service/{service}")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookingsByService(@PathVariable String service) {
        try {
            List<Booking> bookings = bookingService.getBookingsByService(service);
            return ResponseEntity.ok(new ApiResponse<>(true, "Bookings retrieved successfully", bookings));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving bookings", e.getMessage()));
        }
    }

    @GetMapping("/person/{name}")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookingsByPerson(@PathVariable String name) {
        try {
            List<Booking> bookings = bookingService.getBookingsByPerson(name);
            return ResponseEntity.ok(new ApiResponse<>(true, "Bookings retrieved successfully", bookings));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving bookings", e.getMessage()));
        }
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookingsByDate(@PathVariable String date) {
        try {
            List<Booking> bookings = bookingService.getBookingsByDate(date);
            return ResponseEntity.ok(new ApiResponse<>(true, "Bookings retrieved successfully", bookings));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving bookings", e.getMessage()));
        }
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookingsByPhone(@PathVariable String phone) {
        try {
            List<Booking> bookings = bookingService.getBookingsByPhone(phone);
            return ResponseEntity.ok(new ApiResponse<>(true, "Bookings retrieved successfully", bookings));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving bookings", e.getMessage()));
        }
    }

    @GetMapping("/availability/{date}/{timeSlot}/{service}")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getAvailableSlots(
            @PathVariable String date,
            @PathVariable String timeSlot,
            @PathVariable String service) {
        try {
            int availableSlots = bookingService.getAvailableSlotsForService(date, timeSlot, service);
            int bookedSlots = bookingService.getBookingCountForSlot(date, timeSlot, service);
            
            Map<String, Integer> availability = new HashMap<>();
            availability.put("booked", bookedSlots);
            availability.put("available", availableSlots);
            availability.put("capacity", 4);
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Availability retrieved successfully", availability));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving availability", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> updateBooking(@PathVariable String id, @RequestBody Booking booking) {
        try {
            booking.setId(id);
            boolean updated = bookingService.updateBooking(id, booking);
            if (updated) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Booking updated successfully", true));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Booking not found", false));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error updating booking", e.getMessage()));
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Boolean>> cancelBooking(@PathVariable String id) {
        try {
            boolean cancelled = bookingService.cancelBooking(id);
            if (cancelled) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Booking cancelled successfully and slot updated", true));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Booking not found", false));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error cancelling booking", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteBooking(@PathVariable String id) {
        try {
            boolean deleted = bookingService.deleteBooking(id);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Booking deleted successfully and slot updated", true));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Booking not found", false));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error deleting booking", e.getMessage()));
        }
    }

    @PutMapping("/{id}/rate")
    public ResponseEntity<ApiResponse<Boolean>> addRatingToBooking(
            @PathVariable String id,
            @RequestBody Map<String, Integer> body) {
        try {
            Integer rating = body.get("rating");
            boolean rated = bookingService.addRatingToBooking(id, rating);
            if (rated) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Rating added successfully", true));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Booking not found", false));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Invalid rating: " + e.getMessage(), false));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error adding rating", e.getMessage()));
        }
    }

    @PutMapping("/{id}/reschedule")
    public ResponseEntity<ApiResponse<Boolean>> rescheduleBooking(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        try {
            String newDate = body.get("newDate");
            String newTimeSlot = body.get("newTimeSlot");
            String newService = body.get("newService");
            boolean rescheduled = bookingService.rescheduleBooking(id, newDate, newTimeSlot, newService);
            if (rescheduled) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Booking rescheduled successfully and slots updated", true));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Booking not found or reschedule failed", false));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Invalid reschedule: " + e.getMessage(), false));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error rescheduling booking", e.getMessage()));
        }
    }
}
