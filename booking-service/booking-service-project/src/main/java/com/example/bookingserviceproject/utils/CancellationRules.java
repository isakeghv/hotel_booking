package com.example.bookingserviceproject.utils;

import com.example.bookingserviceproject.exception.ConflictException;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.BookingDetails;

import java.time.LocalDateTime;

/**
 * When a booking can be cancelled. Only the rules: the cancellation itself is
 * done by {@code CancellationService}.
 */
public final class CancellationRules {

    private CancellationRules(){}

    /**
     * Only upcoming bookings that are not cancelled can be cancelled. Checked in
     * this order, so only the first broken rule is reported.
     *
     * @param booking the booking
     * @throws ConflictException if it is already cancelled, or has started
     */
    public static void checkCanBeCancelled(Booking booking){
        if (booking.isCancelled()) throw new ConflictException("This booking is already cancelled");
        if (booking.getStartTime().isBefore(LocalDateTime.now())){
            throw new ConflictException("This booking has already started, and can no longer be cancelled");
        }
    }

    /**
     * A booking where a guest has checked in to an active room cannot be
     * cancelled, also before its start time (early check-in).
     *
     * @param details the booking with its rooms
     * @throws ConflictException if an active room is checked in
     */
    public static void checkNoGuestCheckedIn(BookingDetails details){
        if (details.hasCheckedInGuest()){
            throw new ConflictException("A guest has already checked in, so this booking can no longer be cancelled");
        }
    }
}
