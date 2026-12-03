package com.example.notificationserviceproject.dto.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * The {@code booking-confirmed} event, sent by the booking-service after a booking is paid and saved.
 *
 * @param userId    the guest who booked
 * @param bookingId the booking; stored with the email but never shown in it
 * @param bookedAt  when the booking was made (UTC)
 * @param from      the earliest check-in of the booking (hotel time)
 * @param to        the latest check-out of the booking (hotel time)
 * @param currency  the currency of all prices, in whole units
 * @param rooms     the booked rooms
 * @param total     the price of the whole booking
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingConfirmedEvent(
        UUID userId,
        UUID bookingId,
        Instant bookedAt,
        LocalDateTime from,
        LocalDateTime to,
        String currency,
        List<Room> rooms,
        int total
) {

    /**
     * One booked room.
     *
     * @param roomType e.g. "Double room"
     * @param variant  e.g. "Breakfast included"
     * @param from     the room's check-in (hotel time)
     * @param to       the room's check-out (hotel time)
     * @param nights   the number of nights
     * @param extras   the room's extras; they have no price of their own
     * @param total    the room's price, including its extras
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Room(
            String roomType,
            String variant,
            LocalDateTime from,
            LocalDateTime to,
            int nights,
            List<Extra> extras,
            int total
    ) {
    }

    /**
     * An extra booked with a room.
     *
     * @param name   e.g. "Parking"
     * @param amount how many were booked
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Extra(
            String name,
            int amount
    ) {
    }
}
