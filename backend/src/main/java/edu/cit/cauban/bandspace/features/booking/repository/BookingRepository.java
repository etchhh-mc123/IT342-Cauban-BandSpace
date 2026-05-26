package edu.cit.cauban.bandspace.features.booking.repository;

import edu.cit.cauban.bandspace.features.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // CRITICAL: Checks if a specific room already has a booking at this exact date and time
    boolean existsByRoomIdAndBookingDateAndStartTime(Long roomId, LocalDate date, LocalTime time);

    // Fetch all bookings for a specific room on a specific date (used for deep overlap validation)
    List<Booking> findByRoomIdAndBookingDate(Long roomId, LocalDate date);

    // Used to retrieve a specific musician's history as per SDD Journey 2
    List<Booking> findByUserId(Long userId);

    // Admin: Fetch all bookings for a specific room (for calendar slot display)
    List<Booking> findByRoomId(Long roomId);
}