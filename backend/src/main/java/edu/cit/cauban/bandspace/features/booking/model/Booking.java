package edu.cit.cauban.bandspace.features.booking.model;

import edu.cit.cauban.bandspace.features.auth.model.User;
import edu.cit.cauban.bandspace.features.studios.model.Room;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Links to the musician who booked [cite: 208]

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room; // Links to the specific studio [cite: 209]

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "duration_hours", nullable = false)
    private int durationHours;

    @Column(nullable = false)
    private String status = "CONFIRMED"; // Default status as per SDD [cite: 193]

    public Booking() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}