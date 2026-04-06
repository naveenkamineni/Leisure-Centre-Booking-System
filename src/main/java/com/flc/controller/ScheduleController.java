package com.flc.controller;

import com.flc.model.ApiResponse;
import com.flc.model.WeekSchedule;
import com.flc.service.BookingService;
import com.flc.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "*")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private BookingService bookingService;

    @GetMapping("/week/{weekNumber}")
    public ResponseEntity<ApiResponse<WeekSchedule>> getWeekSchedule(@PathVariable int weekNumber) {
        try {
            WeekSchedule schedule = scheduleService.getWeekSchedule(weekNumber);
            
            // Update availability based on actual bookings using SPECIFIC DATE not day name
            schedule.getDays().forEach(day -> 
                day.getTimeSlots().forEach(slot -> {
                    int bookingCount = bookingService.getBookingCountForSlot(day.getDate(), slot.getTime(), slot.getExercise());
                    slot.setBookings(bookingCount);
                    slot.setAvailability(slot.getMaxCapacity() - bookingCount);
                    
                    // Log for debugging
                    System.out.println("Schedule DEBUG - Date: " + day.getDate() + 
                            ", Time: " + slot.getTime() + 
                            ", Service: " + slot.getExercise() + 
                            ", Bookings: " + bookingCount + 
                            ", Availability: " + (slot.getMaxCapacity() - bookingCount));
                })
            );
            
            return ResponseEntity.ok(new ApiResponse<>(true, "Schedule retrieved successfully", schedule));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving schedule", e.getMessage()));
        }
    }

    @GetMapping("/week/current")
    public ResponseEntity<ApiResponse<WeekSchedule>> getCurrentWeekSchedule() {
        return getWeekSchedule(1);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<WeekSchedule>> getScheduleByDate(@PathVariable String date) {
        try {
            int weekNumber = scheduleService.getWeekNumberForDate(date);
            return getWeekSchedule(weekNumber);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error retrieving schedule for date", e.getMessage()));
        }
    }

    @PostMapping("/update-availability")
    public ResponseEntity<ApiResponse<Boolean>> updateAvailability(
            @RequestParam String day,
            @RequestParam String time,
            @RequestParam int bookingCount) {
        try {
            boolean updated = scheduleService.updateTimeSlotBooking(day, time, bookingCount);
            if (updated) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Availability updated successfully", true));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Failed to update availability", false));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error updating availability", e.getMessage()));
        }
    }
}
