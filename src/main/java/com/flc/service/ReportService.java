package com.flc.service;

import com.flc.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ScheduleService scheduleService;

    public ReportResponse generateReport(String fromDate, String toDate) {
        List<DayReport> reports = new ArrayList<>();
        List<Booking> allBookings = bookingService.getAllBookings();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate from = LocalDate.parse(fromDate, formatter);
        LocalDate to = LocalDate.parse(toDate, formatter);

        // Swap dates if from is after to (invalid range)
        if (from.isAfter(to)) {
            LocalDate temp = from;
            from = to;
            to = temp;
        }

        // Calculate which weeks are needed to cover the date range
        int weekFrom = scheduleService.getWeekNumberForDate(fromDate);
        int weekTo = scheduleService.getWeekNumberForDate(toDate);

        // Collect all day schedules from all weeks in the range
        List<DaySchedule> allDaySchedules = new ArrayList<>();
        for (int week = weekFrom; week <= weekTo; week++) {
            WeekSchedule weekSchedule = scheduleService.getWeekSchedule(week);
            allDaySchedules.addAll(weekSchedule.getDays());
        }

        // Generate report for each day in the date range (only weekends)
        LocalDate current = from;
        while (!current.isAfter(to)) {
            // Only include Saturdays and Sundays
            if (current.getDayOfWeek() == DayOfWeek.SATURDAY || current.getDayOfWeek() == DayOfWeek.SUNDAY) {
                String dateStr = current.format(formatter);
                String dayName = current.getDayOfWeek().toString();

                // Filter bookings for this specific date
                List<Booking> dayBookings = allBookings.stream()
                        .filter(b -> b.getDate().equals(dateStr) && "CONFIRMED".equals(b.getStatus()))
                        .collect(Collectors.toList());

                // Find all DaySchedule entries that match this date
                List<DaySchedule> daySchedules = allDaySchedules.stream()
                        .filter(d -> d.getDate().equals(dateStr))
                        .collect(Collectors.toList());

                List<TimeSlotReport> timeSlotReports = new ArrayList<>();

                if (!daySchedules.isEmpty()) {
                    DaySchedule daySchedule = daySchedules.get(0);
                    for (TimeSlot slot : daySchedule.getTimeSlots()) {
                        String timeStr = slot.getTime();
                        String exercise = slot.getExercise();

                        // Find all bookings for this time slot and exercise
                        List<Booking> slotBookings = dayBookings.stream()
                                .filter(b -> b.getTimeSlot().equals(timeStr) && b.getService().equals(exercise))
                                .collect(Collectors.toList());

                        int bookingCount = slotBookings.size();
                        double income = slotBookings.stream()
                                .mapToDouble(Booking::getPrice)
                                .sum();

                        Double averageRating = null;
                        List<Integer> ratings = slotBookings.stream()
                                .filter(b -> b.getRating() != null)
                                .map(Booking::getRating)
                                .collect(Collectors.toList());

                        if (!ratings.isEmpty()) {
                            double avgRating = ratings.stream()
                                    .mapToInt(Integer::intValue)
                                    .average()
                                    .orElse(0.0);
                            averageRating = Math.round(avgRating * 10.0) / 10.0;
                        }

                        TimeSlotReport report = new TimeSlotReport(
                                timeStr,
                                exercise,
                                bookingCount,
                                income,
                                averageRating
                        );
                        timeSlotReports.add(report);
                    }
                }

                DayReport dayReport = new DayReport(dateStr, dayName, timeSlotReports);
                reports.add(dayReport);
            }

            current = current.plusDays(1);
        }

        // Calculate the highest-income exercise across all days
        ExerciseIncomeSummary highestIncomeExercise = calculateHighestIncomeExercise(reports);

        return new ReportResponse(reports, highestIncomeExercise);
    }

    private ExerciseIncomeSummary calculateHighestIncomeExercise(List<DayReport> reports) {
        Map<String, double[]> exerciseSummary = new HashMap<>();

        // Aggregate income and bookings by exercise
        for (DayReport dayReport : reports) {
            for (TimeSlotReport timeSlot : dayReport.getTimeSlots()) {
                String exercise = timeSlot.getExercise();
                double income = timeSlot.getIncome();
                int bookings = timeSlot.getBookings();

                exerciseSummary.putIfAbsent(exercise, new double[]{0, 0});
                double[] values = exerciseSummary.get(exercise);
                values[0] += income;
                values[1] += bookings;
            }
        }

        // Find the exercise with the highest income
        ExerciseIncomeSummary highest = null;
        double maxIncome = 0;

        for (Map.Entry<String, double[]> entry : exerciseSummary.entrySet()) {
            double[] values = entry.getValue();
            if (values[0] > maxIncome) {
                maxIncome = values[0];
                highest = new ExerciseIncomeSummary(entry.getKey(), values[0], (int) values[1]);
            }
        }

        return highest;
    }
}
