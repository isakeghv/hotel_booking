package com.example.bookingserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * A paid booking. Bookings are never deleted: cancellations are recorded in
 * their own tables. The booking is cancelled exactly when it has a
 * {@link CancelledBooking}, added when the booking is cancelled as a whole, or
 * its last active room is cancelled.
 * <p>
 * The rooms and extras are not mapped as collections here: they are loaded
 * with their own repositories, one query per table, so paging stays in the database.
 */
@Entity
@Table(name = "bookings")
public class Booking extends AssignedIdEntity {

    // The cart's bookingId, created when the first room was added
    @Id
    private UUID bookingId;

    @Column(nullable = false)
    private UUID userId;

    // Earliest check-in of the booking's rooms (local hotel time)
    @Column(nullable = false)
    private LocalDateTime startTime;

    // Latest check-out of the booking's rooms (local hotel time)
    @Column(nullable = false)
    private LocalDateTime endTime;

    // Whole units of the currency, rooms and extras included
    @Column(nullable = false)
    private int totalPrice;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private Instant createdAt;

    // Null unless cancelled as a whole. Hibernate cannot load this inverse side lazily, so the
    // queries that read it fetch it with @EntityGraph(attributePaths = "cancellation"), instead of one query per booking
    @OneToOne(mappedBy = "booking")
    private CancelledBooking cancellation;

    /**
     * Required by JPA.
     */
    protected Booking(){}

    /**
     * Creates a new, not cancelled booking.
     *
     * @param bookingId  the cart's bookingId
     * @param userId     the id of the user who booked
     * @param startTime  the earliest check-in of the booking's rooms
     * @param endTime    the latest check-out of the booking's rooms
     * @param totalPrice the price of the whole booking
     * @param currency   the currency of the price
     * @param createdAt  when the booking was made
     */
    public Booking(UUID bookingId, UUID userId, LocalDateTime startTime, LocalDateTime endTime,
                   int totalPrice, String currency, Instant createdAt){
        this.bookingId = bookingId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalPrice = totalPrice;
        this.currency = currency;
        this.createdAt = createdAt;
    }

    @Override
    public UUID getId(){
        return bookingId;
    }

    public UUID getBookingId(){
        return bookingId;
    }

    public UUID getUserId(){
        return userId;
    }

    public LocalDateTime getStartTime(){
        return startTime;
    }

    public LocalDateTime getEndTime(){
        return endTime;
    }

    public int getTotalPrice(){
        return totalPrice;
    }

    public String getCurrency(){
        return currency;
    }

    public Instant getCreatedAt(){
        return createdAt;
    }

    /**
     * @return the cancellation of the whole booking, or null if it is not cancelled
     */
    public CancelledBooking getCancellation(){
        return cancellation;
    }

    /**
     * @return true if the booking is cancelled as a whole. Its rooms and extras count as cancelled too
     */
    public boolean isCancelled(){
        return cancellation != null;
    }

    /**
     * Links the booking to its new cancellation, so it reads as cancelled in the
     * same transaction. Called by {@link CancelledBooking} when it is created.
     *
     * @param cancellation the cancellation
     */
    void setCancellation(CancelledBooking cancellation){
        this.cancellation = cancellation;
    }

    /**
     * @return the number of nights, from the earliest check-in date to the latest check-out date
     */
    public int getNights(){
        return (int) ChronoUnit.DAYS.between(startTime.toLocalDate(), endTime.toLocalDate());
    }
}
