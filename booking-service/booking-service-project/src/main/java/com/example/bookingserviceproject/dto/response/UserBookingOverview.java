package com.example.bookingserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
        @Schema(description = "The id of the booking, used to open it")
        UUID bookingId,
        @Schema(description = "The number of active rooms, or every room for a cancelled booking", example = "2")
        int rooms,
        @Schema(description = "The earliest check-in of the booking's rooms", example = "2026-12-05T15:00:00")
        LocalDateTime from,
        @Schema(description = "The latest check-out of the booking's rooms", example = "2026-12-08T12:00:00")
        LocalDateTime to,
        @Schema(description = "The number of nights, from `from` to `to`", example = "3")
        int nights,
        @Schema(description = "True if the booking is cancelled as a whole")
        boolean cancelled
) {}
