package com.example.bookingserviceproject.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * One booking in the staff's list of a user's bookings. The same content as
 * {@link StaffBookingOverview}, without the user (the list returns it once),
 * and with {@code cancelled}, as the list mixes live and cancelled bookings.
 *
 * @param bookingId the id of the booking, used to open it
 * @param rooms     the number of active rooms for a live booking, or every room for a cancelled one
 * @param from      the earliest check-in of the booking's rooms
 * @param to        the latest check-out of the booking's rooms
 * @param nights    the number of nights, from {@code from} to {@code to}
 * @param cancelled true if the booking is cancelled as a whole
 */
public record UserBookingOverview(
        UUID bookingId,
        int rooms,
        LocalDateTime from,
        LocalDateTime to,
        int nights,
        boolean cancelled
) {}
