package edu.cit.cauban.bandspace.features.booking.controller;

import edu.cit.cauban.bandspace.features.booking.model.Booking;
import edu.cit.cauban.bandspace.features.booking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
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

    // Admin: Fetch ALL bookings across all rooms (master calendar view)
    @GetMapping("/bookings/all")
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    // Calendar: Fetch all bookings for a specific room (slot conflict checking)
    @GetMapping("/bookings/room/{roomId}")
    public List<Booking> getBookingsByRoom(@PathVariable Long roomId) {
        return bookingService.getBookingsByRoom(roomId);
    }

    // Admin: Cancel any booking by ID
    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            bookingService.cancelBooking(id);
            return ResponseEntity.ok("Booking cancelled successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    // Admin: Confirm or Decline a booking
    @PatchMapping("/bookings/{id}/status")
    public ResponseEntity<?> updateBookingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String newStatus = body.getOrDefault("status", "").toUpperCase();
            String reason = body.getOrDefault("reason", "");

            if (!newStatus.equals("CONFIRMED") && !newStatus.equals("DECLINED")) {
                return ResponseEntity.badRequest().body("Status must be CONFIRMED or DECLINED.");
            }

            Booking updated = bookingService.updateBookingStatus(id, newStatus, reason);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
}