package com.example.bookingserviceproject.repository;

import com.example.bookingserviceproject.model.CancelledBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Bookings cancelled as a whole. Only used to save: a booking's cancellation is
 * loaded with the booking itself ({@code Booking.getCancellation()}).
 */
public interface CancelledBookingRepository extends JpaRepository<CancelledBooking, UUID> {
}
