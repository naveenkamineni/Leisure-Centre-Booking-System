package com.flc.service;

import com.flc.model.DaySchedule;
import com.flc.model.TimeSlot;
import com.flc.model.WeekSchedule;
import com.flc.util.JsonFileHandler;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ScheduleService {

    @Value("${flc.data.path:./data}")
    private String dataPath;

    private static final String SCHEDULE_FILE = "schedule.json";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_CAPACITY = 4;
    
    @Autowired
    private BookingService bookingService;

    public int getWeekNumberForDate(String dateStr) {
        ensureDataPath();
        String filePath = dataPath + File.separator + SCHEDULE_FILE;
        
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            JsonObject scheduleJson = new Gson().fromJson(content, JsonObject.class);
            
            if (scheduleJson.has("startDate")) {
                String startDateStr = scheduleJson.get("startDate").getAsString();
                LocalDate startDate = LocalDate.parse(startDateStr, DATE_FORMAT);
                LocalDate selectedDate = LocalDate.parse(dateStr, DATE_FORMAT);
                
                // Calculate week number
                long daysDifference = ChronoUnit.DAYS.between(startDate, selectedDate);
                int weekNumber = (int) (daysDifference / 7) + 1;
                
                return Math.max(1, weekNumber); // Never return week 0 or negative
            }
        } catch (Exception e) {
            System.err.println("Error calculating week number for date: " + e.getMessage());
        }
        
        return 1; // Default to week 1 if calculation fails
    }

    public WeekSchedule getWeekSchedule(int weekNumber) {
        ensureDataPath();
        String filePath = dataPath + File.separator + SCHEDULE_FILE;
        File file = new File(filePath);

        if (!file.exists()) {
            return generateInitialSchedule(weekNumber);
        }

        try {
            // Read the pattern-based schedule
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            JsonObject scheduleJson = new Gson().fromJson(content, JsonObject.class);
            
            // Check if it's the new pattern format or old format
            if (scheduleJson.has("pattern")) {
                // New pattern-based format
                return generateScheduleFromPattern(scheduleJson, weekNumber);
            } else {
                // Old format (backward compatibility)
                WeekSchedule schedule = JsonFileHandler.readFromFile(filePath, WeekSchedule.class);
                if (schedule == null) {
                    return generateInitialSchedule(weekNumber);
                }
                updateAvailabilityFromBookings(schedule);
                return schedule;
            }
        } catch (Exception e) {
            return generateInitialSchedule(weekNumber);
        }
    }

    private WeekSchedule generateScheduleFromPattern(JsonObject scheduleJson, int weekNumber) {
        try {
            WeekSchedule weekSchedule = new WeekSchedule();
            weekSchedule.setWeek("Week-" + weekNumber);

            // Parse pattern
            JsonObject pattern = scheduleJson.getAsJsonObject("pattern");
            String startDateStr = scheduleJson.get("startDate").getAsString();
            LocalDate startDate = LocalDate.parse(startDateStr, DATE_FORMAT);

            List<DaySchedule> daySchedules = new ArrayList<>();

            // Find the Saturday of the requested week
            LocalDate saturdayDate = startDate;
            if (weekNumber > 1) {
                saturdayDate = startDate.plusWeeks(weekNumber - 1);
            }

            String[] days = {"Saturday", "Sunday"};

            for (int dayIdx = 0; dayIdx < days.length; dayIdx++) {
                LocalDate dayDate = saturdayDate.plusDays(dayIdx);
                DaySchedule daySchedule = new DaySchedule();
                daySchedule.setDay(days[dayIdx]);
                daySchedule.setDate(dayDate.format(DATE_FORMAT));

                List<TimeSlot> timeSlots = new ArrayList<>();
                
                // Get exercises for this day from pattern
                String[] exercises = parseArray(pattern, days[dayIdx]);
                String[] times = {"Morning", "Afternoon", "Evening"};
                
                for (int i = 0; i < times.length && i < exercises.length; i++) {
                    TimeSlot slot = new TimeSlot();
                    slot.setTime(times[i]);
                    slot.setExercise(exercises[i]);
                    slot.setBookings(0);
                    slot.setMaxCapacity(MAX_CAPACITY);
                    slot.setAvailability(MAX_CAPACITY);
                    timeSlots.add(slot);
                }
                
                daySchedule.setTimeSlots(timeSlots);
                daySchedules.add(daySchedule);
            }

            weekSchedule.setDays(daySchedules);
            updateAvailabilityFromBookings(weekSchedule);
            return weekSchedule;
        } catch (Exception e) {
            return generateInitialSchedule(weekNumber);
        }
    }

    private String[] parseArray(JsonObject json, String key) {
        if (!json.has(key)) {
            return new String[]{};
        }
        
        List<String> exercises = new ArrayList<>();
        var slots = json.getAsJsonArray(key);
        for (var slot : slots) {
            if (slot.isJsonObject()) {
                String exercise = slot.getAsJsonObject().get("exercise").getAsString();
                exercises.add(exercise);
            }
        }
        return exercises.toArray(new String[0]);
    }

    // Calculate availability based on actual bookings
    private void updateAvailabilityFromBookings(WeekSchedule schedule) {
        for (DaySchedule daySchedule : schedule.getDays()) {
            for (TimeSlot slot : daySchedule.getTimeSlots()) {
                // Get actual booking count from bookings using DATE instead of just day name
                int actualBookings = bookingService.getBookingCountForSlot(
                    daySchedule.getDate(),  // Use specific date, not day name
                    slot.getTime(), 
                    slot.getExercise()
                );
                int availability = MAX_CAPACITY - actualBookings;
                
                slot.setBookings(actualBookings);
                slot.setAvailability(availability);
            }
        }
    }

    public WeekSchedule generateInitialSchedule(int weekNumber) {
        WeekSchedule weekSchedule = new WeekSchedule();
        weekSchedule.setWeek("Week-" + weekNumber);

        List<DaySchedule> daySchedules = new ArrayList<>();

        // Generate schedules for the next 12 weeks (all Saturdays and Sundays)
        LocalDate currentDate = LocalDate.now();
        
        // Find the next Saturday (or today if today is Saturday)
        LocalDate saturdayDate = currentDate;
        while (saturdayDate.getDayOfWeek().getValue() != 6) { // 6 = Saturday
            saturdayDate = saturdayDate.plusDays(1);
        }

        String[] days = {"Saturday", "Sunday"};
        String[][] schedulePattern = {
            {"Yoga", "Zumba", "Aquacise"}, // Saturday
            {"Body Fit", "Body Blitz", "Yoga"}  // Sunday
        };
        String[] times = {"Morning", "Afternoon", "Evening"};
        
        // Generate schedules for 12 weeks (24 days - 12 Saturdays and 12 Sundays)
        for (int week = 0; week < 12; week++) {
            LocalDate weekStartDate = saturdayDate.plusWeeks(week);
            
            for (int dayIdx = 0; dayIdx < days.length; dayIdx++) {
                LocalDate dayDate = weekStartDate.plusDays(dayIdx);
                DaySchedule daySchedule = new DaySchedule();
                daySchedule.setDay(days[dayIdx]);
                daySchedule.setDate(dayDate.format(DATE_FORMAT));

                List<TimeSlot> timeSlots = new ArrayList<>();
                for (int i = 0; i < times.length; i++) {
                    TimeSlot slot = new TimeSlot();
                    slot.setTime(times[i]);
                    slot.setExercise(schedulePattern[dayIdx][i]);
                    slot.setBookings(0);
                    slot.setMaxCapacity(MAX_CAPACITY);
                    slot.setAvailability(MAX_CAPACITY);
                    timeSlots.add(slot);
                }
                daySchedule.setTimeSlots(timeSlots);
                daySchedules.add(daySchedule);
            }
        }

        weekSchedule.setDays(daySchedules);
        return weekSchedule;
    }

    public void saveSchedule(WeekSchedule schedule) {
        ensureDataPath();
        String filePath = dataPath + File.separator + SCHEDULE_FILE;
        JsonFileHandler.writeToFile(filePath, schedule);
    }

    public boolean updateTimeSlotBooking(String day, String time, int newBookingCount) {
        WeekSchedule schedule = getWeekSchedule(1);
        
        for (DaySchedule daySchedule : schedule.getDays()) {
            if (daySchedule.getDay().equals(day)) {
                for (TimeSlot slot : daySchedule.getTimeSlots()) {
                    if (slot.getTime().equals(time)) {
                        slot.setBookings(newBookingCount);
                        slot.setAvailability(MAX_CAPACITY - newBookingCount);
                        saveSchedule(schedule);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void ensureDataPath() {
        File dir = new File(dataPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
