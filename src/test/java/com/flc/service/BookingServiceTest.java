package com.flc.service;

import com.flc.model.Booking;
import com.flc.model.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private DatabaseService databaseService;

    @Mock
    private SlotService slotService;

    @InjectMocks
    private BookingService bookingService;

    private Database database;

    @BeforeEach
    void setUp() {
        database = new Database();
        when(databaseService.loadDatabase()).thenReturn(database);
    }

    @Test
    void createBooking_confirmsBookingAndUpdatesSlot() {
        Booking booking = new Booking();
        booking.setName("Alice");
        booking.setService("Yoga");
        booking.setDay("Monday");
        booking.setDate("2026-04-06");
        booking.setTimeSlot("09:00");
        booking.setTime("09:00");
        booking.setPhone("01234 56789");
        booking.setPrice(25.0);
        booking.setStatus("CONFIRMED");
        booking.setNotes("First booking");

        Booking result = bookingService.createBooking(booking);

        assertNotNull(result.getId(), "Booking ID should be generated");
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals("0123456789", result.getPhone());
        assertEquals(1, database.getBookings().size());
        verify(slotService).updateSlot("2026-04-06", "09:00", "Yoga", 1);
    }

    @Test
    void createBooking_duplicateBookingThrowsException() {
        Booking existingBooking = new Booking();
        existingBooking.setId("existing");
        existingBooking.setName("Alice");
        existingBooking.setService("Yoga");
        existingBooking.setDate("2026-04-06");
        existingBooking.setTimeSlot("09:00");
        existingBooking.setStatus("CONFIRMED");
        existingBooking.setPhone("0123456789");
        database.setBookings(List.of(existingBooking));

        Booking booking = new Booking();
        booking.setName("Alice");
        booking.setService("Yoga");
        booking.setDay("Monday");
        booking.setDate("2026-04-06");
        booking.setTimeSlot("09:00");
        booking.setPhone("0123456789");
        booking.setStatus("CONFIRMED");

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(booking));

        assertTrue(thrown.getMessage().contains("You already have a booking"));
    }

    @Test
    void getBookingsByPhone_returnsMatchingBookings() {
        Booking booking = new Booking();
        booking.setId("booking-1");
        booking.setName("Bob");
        booking.setService("Pilates");
        booking.setDate("2026-04-07");
        booking.setTimeSlot("10:00");
        booking.setStatus("CONFIRMED");
        booking.setPhone("01234-56789");
        database.setBookings(List.of(booking));

        List<Booking> result = bookingService.getBookingsByPhone("01234 56789");

        assertEquals(1, result.size());
        assertEquals("booking-1", result.get(0).getId());
    }

    @Test
    void addRatingToBooking_returnsTrueWhenBookingFound() {
        Booking booking = new Booking();
        booking.setId("booking-1");
        booking.setName("Carol");
        booking.setService("Swim");
        booking.setDate("2026-04-08");
        booking.setTimeSlot("11:00");
        booking.setStatus("CONFIRMED");
        booking.setPhone("0123456789");
        database.setBookings(List.of(booking));

        boolean result = bookingService.addRatingToBooking("booking-1", 4);

        assertTrue(result);
        assertEquals(4, database.getBookings().get(0).getRating());
    }
}
