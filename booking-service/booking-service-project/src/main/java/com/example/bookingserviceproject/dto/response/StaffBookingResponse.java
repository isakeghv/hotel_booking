package com.example.bookingserviceproject.dto.response;

import com.example.bookingserviceproject.model.CancelledBy;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * A booking as staff see it, with every room, its variant, extras, prices and
 * cancellations. Prices are whole units of {@code currency}.
 *
 * @param bookingId   the id of the booking
 * @param bookedAt    when the booking was made (UTC)
 * @param user        the guest who booked. Always present
 * @param from        the earliest check-in of the booking's rooms
 * @param to          the latest check-out of the booking's rooms
 * @param nights      the number of nights, from {@code from} to {@code to}
 * @param currency    the currency of the prices
 * @param total       the sum of the rooms' totals. Not changed by cancelling the whole booking
 * @param cancelled   true if the booking is cancelled as a whole
 * @param cancelledBy who cancelled the booking as a whole, or null
 * @param cancelledAt when the booking was cancelled as a whole (UTC), or null
 * @param items       the rooms, by check-in, then room number
 */
public record StaffBookingResponse(
        @Schema(description = "The id of the booking")
        UUID bookingId,
        @Schema(description = "When the booking was made (UTC)")
        Instant bookedAt,
        @Schema(description = "The guest who booked")
        UserResponse user,
        @Schema(description = "The earliest check-in of the booking's rooms", example = "2026-12-05T15:00:00")
        LocalDateTime from,
        @Schema(description = "The latest check-out of the booking's rooms", example = "2026-12-08T12:00:00")
        LocalDateTime to,
        @Schema(description = "The number of nights, from `from` to `to`", example = "3")
        int nights,
        @Schema(description = "The currency of the prices", example = "USD")
        String currency,
        @Schema(description = "The sum of the rooms' totals. Not changed by cancelling the whole booking", example = "1040")
        int total,
        @Schema(description = "True if the booking is cancelled as a whole")
        boolean cancelled,
        @Schema(description = "Who cancelled the booking as a whole: CUSTOMER or STAFF. Null if not cancelled")
        CancelledBy cancelledBy,
        @Schema(description = "When the booking was cancelled as a whole (UTC). Null if not cancelled")
        Instant cancelledAt,
        @Schema(description = "The rooms, by check-in, then room number")
        List<Item> items
) {
    /**
     * One booked room.
     *
     * @param itemId      the id of the room in the booking
     * @param roomNumber  the room number. Staff only
     * @param roomTypeId  the id of the room type in inventory
     * @param roomType    the room type's name, as booked
     * @param image       the room type's primary image. Always present
     * @param variant     the variant, as booked, with what it includes
     * @param from        the room's check-in
     * @param to          the room's check-out
     * @param nights      the room's number of nights
     * @param price       the room alone, as booked
     * @param total       the room plus its extras, without what was refunded
     * @param cancelled   true if the room is cancelled, on its own or with the booking
     * @param cancelledBy who cancelled the room: on its own, or else the booking. Null if not cancelled
     * @param cancelledAt when the room was cancelled (UTC), from the same cancellation as {@code cancelledBy}. Null if not cancelled
     * @param checkedIn   true if the guest has checked in
     * @param checkedOut  true if the guest has checked out
     * @param extras      the room's extras, by name
     */
    @Schema(description = "A booked room, with its variant, extras, cancellation and check-in status")
    public record Item(
            UUID itemId,
            int roomNumber,
            UUID roomTypeId,
            String roomType,
            ImageResponse image,
            Variant variant,
            LocalDateTime from,
            LocalDateTime to,
            int nights,
            int price,
            int total,
            boolean cancelled,
            CancelledBy cancelledBy,
            Instant cancelledAt,
            boolean checkedIn,
            boolean checkedOut,
            List<Extra> extras
    ) {}

    /**
     * The variant of a booked room.
     *
     * @param variantId   the id of the variant in inventory
     * @param variantName the variant's name, as booked
     * @param includes    the extras included with the variant, from inventory. Empty if none, or if inventory could not be asked
     */
    @Schema(description = "The variant of a booked room, with what it includes")
    public record Variant(
            UUID variantId,
            String variantName,
            List<Include> includes
    ) {}

    /**
     * An extra included with a variant.
     *
     * @param extraId the id of the extra in inventory
     * @param name    the name of the extra
     * @param amount  how many are included
     */
    @Schema(description = "An extra included with a variant")
    public record Include(
            UUID extraId,
            String name,
            int amount
    ) {}

    /**
     * An extra on a booked room.
     *
     * @param extraId     the id of the extra in inventory
     * @param name        the name of the extra
     * @param amount      how many
     * @param price       the extra's price for the room's stay, as booked
     * @param cancelled   true if the extra is cancelled, on its own or with its room or the booking
     * @param cancelledBy who cancelled the extra: on its own, or else its room, or else the booking. Null if not cancelled
     * @param cancelledAt when the extra was cancelled (UTC), from the same cancellation as {@code cancelledBy}. Null if not cancelled
     */
    @Schema(description = "An extra on a booked room")
    public record Extra(
            UUID extraId,
            String name,
            int amount,
            int price,
            boolean cancelled,
            CancelledBy cancelledBy,
            Instant cancelledAt
    ) {}
}
