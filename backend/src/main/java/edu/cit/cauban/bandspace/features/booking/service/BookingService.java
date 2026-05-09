package edu.cit.cauban.bandspace.features.booking.service;

import edu.cit.cauban.bandspace.features.booking.model.Booking;
import edu.cit.cauban.bandspace.features.booking.repository.BookingRepository;
import edu.cit.cauban.bandspace.features.studios.model.Room;
import edu.cit.cauban.bandspace.features.studios.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    // Main Feature Logic: Fetching the Room Catalog
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // Main Feature Logic: Processing a Booking with Validation
    public Booking createBooking(Booking booking) {
        // SDD REQUIREMENT: Validate slot availability (Double-booking prevention)
        boolean isSlotTaken = bookingRepository.existsByRoomIdAndBookingDateAndStartTime(
                booking.getRoom().getId(),
                booking.getBookingDate(),
                booking.getStartTime()
        );

        if (isSlotTaken) {
            // This error message will be caught by the Controller and sent to React
            throw new RuntimeException("Slot already booked.");
        }

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }
}