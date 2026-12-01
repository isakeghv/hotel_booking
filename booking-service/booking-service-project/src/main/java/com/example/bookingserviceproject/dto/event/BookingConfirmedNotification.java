package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Sent on {@code booking-confirmed} when a booking is paid and saved, so the
 * notification-service sends the confirmation email. Only what the user needs
 * for an overview of the booking: no room numbers and no inventory ids.
 *
 * @param userId    used by the notification-service to get the user's email from the user-service
 * @param bookingId only used to make sure each email is sent once. Not shown to the user
 * @param bookedAt  when the booking was made (UTC)
 * @param from      the earliest check-in of the booking's rooms (local hotel time)
 * @param to        the latest check-out of the booking's rooms (local hotel time)
 * @param currency  the currency of all prices
 * @param rooms     the booked rooms
 * @param total     the price of the whole booking
 */
@Schema(description = "A booking is paid and saved. The notification-service emails the confirmation to the guest")
public record BookingConfirmedNotification(
        @Schema(description = "The guest. The notification-service gets their email from the user-service", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId,
        @Schema(description = "Only used to send each email once. Not shown to the guest", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID bookingId,
        @Schema(description = "When the booking was made (UTC)", example = "2026-11-20T09:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant bookedAt,
        @Schema(description = "The earliest check-in of the booking's rooms, local hotel time", example = "2026-12-05T15:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime from,
        @Schema(description = "The latest check-out of the booking's rooms, local hotel time", example = "2026-12-08T12:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime to,
        @Schema(description = "The currency of all prices", example = "USD", requiredMode = Schema.RequiredMode.REQUIRED)
        String currency,
        @Schema(description = "The booked rooms", requiredMode = Schema.RequiredMode.REQUIRED)
        List<Room> rooms,
        @Schema(description = "The price of the whole booking", example = "1040", requiredMode = Schema.RequiredMode.REQUIRED)
        int total
) {
    /**
     * One booked room.
     *
     * @param roomType the name of the room type
     * @param variant  the name of the variant
     * @param from     check-in date and time
     * @param to       check-out date and time
     * @param nights   the number of nights
     * @param extras   the extras on the room
     * @param total    the price of the room including its extras, for its nights
     */
    @Schema(description = "A booked room, with its extras. Its total includes the extras")
    public record Room(
            @Schema(description = "The name of the room type", example = "Double room", requiredMode = Schema.RequiredMode.REQUIRED)
            String roomType,
            @Schema(description = "The name of the variant", example = "Breakfast included", requiredMode = Schema.RequiredMode.REQUIRED)
            String variant,
            @Schema(description = "Check-in date and time, local hotel time", example = "2026-12-05T15:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
            LocalDateTime from,
            @Schema(description = "Check-out date and time, local hotel time", example = "2026-12-08T12:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
            LocalDateTime to,
            @Schema(description = "The number of nights", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
            int nights,
            @Schema(description = "The extras on the room. Empty if none", requiredMode = Schema.RequiredMode.REQUIRED)
            List<Extra> extras,
            @Schema(description = "The price of the room including its extras, for its nights", example = "520", requiredMode = Schema.RequiredMode.REQUIRED)
            int total
    ) {}

    /**
     * One extra on a room. Its price is included in the room's total.
     *
     * @param name   the name of the extra
     * @param amount how many of the extra
     */
    @Schema(description = "An extra on a room. Its price is included in the room's total")
    public record Extra(
            @Schema(description = "The name of the extra", example = "Parking", requiredMode = Schema.RequiredMode.REQUIRED)
            String name,
            @Schema(description = "How many of the extra", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
            int amount
    ) {}
}
