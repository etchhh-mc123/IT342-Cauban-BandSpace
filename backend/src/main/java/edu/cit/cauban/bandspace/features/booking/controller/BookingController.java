package edu.cit.cauban.bandspace.features.booking.controller;

import edu.cit.cauban.bandspace.features.booking.model.Booking;
import edu.cit.cauban.bandspace.features.booking.service.BookingService;
import edu.cit.cauban.bandspace.features.studios.model.Room;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Main Feature: Room Catalog Endpoint
    @GetMapping("/rooms")
    public List<Room> getRooms() {
        return bookingService.getAllRooms();
    }

    // Main Feature: Booking Transactional Endpoint
    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        try {
            // This calls the service logic to check for double-bookings
            Booking savedBooking = bookingService.createBooking(booking);
            return ResponseEntity.status(201).body(savedBooking); // 201 Created
        } catch (RuntimeException e) {
            // Catches the "Slot already booked" error and sends a 409 Conflict
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    // Fetch bookings for the logged-in user dashboard
    @GetMapping("/bookings/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingService.getUserBookings(userId);
    }
}