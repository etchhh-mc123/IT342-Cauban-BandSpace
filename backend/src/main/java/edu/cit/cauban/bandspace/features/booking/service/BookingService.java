package edu.cit.cauban.bandspace.features.booking.service;

import edu.cit.cauban.bandspace.features.booking.model.Booking;
import edu.cit.cauban.bandspace.features.booking.repository.BookingRepository;
import edu.cit.cauban.bandspace.features.auth.service.EmailService;
import edu.cit.cauban.bandspace.features.studios.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final EmailService emailService;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.emailService = emailService;
    }

    // Main Feature Logic: Processing a Booking with Validation
    public Booking createBooking(Booking booking) {
        // SDD REQUIREMENT: Deep validation for past dates/times
        if (booking.getBookingDate().isBefore(java.time.LocalDate.now())) {
            throw new RuntimeException("Cannot book a date in the past.");
        }
        if (booking.getBookingDate().isEqual(java.time.LocalDate.now()) && 
            booking.getStartTime().isBefore(java.time.LocalTime.now())) {
            throw new RuntimeException("Cannot book a past time slot for today.");
        }

        // SDD REQUIREMENT: Validate slot availability (Deep Overlap Prevention)
        java.time.LocalTime newStart = booking.getStartTime();
        java.time.LocalTime newEnd = newStart.plusHours(booking.getDurationHours());

        List<Booking> existingBookings = bookingRepository.findByRoomIdAndBookingDate(
                booking.getRoom().getId(),
                booking.getBookingDate()
        );

        for (Booking existing : existingBookings) {
            // Skip CANCELLED and DECLINED bookings — those slots are free again
            if ("CANCELLED".equals(existing.getStatus()) || "DECLINED".equals(existing.getStatus())) continue;

            java.time.LocalTime existingStart = existing.getStartTime();
            java.time.LocalTime existingEnd = existingStart.plusHours(existing.getDurationHours());

            // True overlap occurs if: New start is before Existing end AND Existing start is before New end
            if (newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd)) {
                // This error message will be caught by the Controller and sent to React
                throw new RuntimeException("This room is already booked during this time period.");
            }
        }

        return bookingRepository.save(booking);
    }

    // Musician: Fetch history for a specific user dashboard
    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    // Admin: Fetch ALL bookings across every room (master calendar)
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Calendar: Fetch bookings for a specific room (for slot conflict display)
    public List<Booking> getBookingsByRoom(Long roomId) {
        return bookingRepository.findByRoomId(roomId);
    }

    // Admin: Cancel a booking by ID
    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }

    // Admin: Update booking status (CONFIRMED or DECLINED) and email the user
    public Booking updateBookingStatus(Long id, String newStatus, String reason) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));

        String oldStatus = booking.getStatus();
        booking.setStatus(newStatus);
        Booking saved = bookingRepository.save(booking);

        // Send notification email to the user
        try {
            emailService.sendBookingStatusEmail(booking, reason);
        } catch (Exception e) {
            System.err.println("Email notification failed: " + e.getMessage());
        }

        return saved;
    }
}