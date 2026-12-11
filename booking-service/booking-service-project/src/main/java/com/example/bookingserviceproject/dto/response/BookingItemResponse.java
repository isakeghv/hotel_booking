package com.example.bookingserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * One booked room, with everything the customer can see about it. Names,
 * prices, dates and statuses are as booked. What the room type and variant
 * include comes from the inventory-service as it is now, and is null if it
 * could not be fetched. Left out on purpose: the room number, and who
 * cancelled and when.
 *
 * @param itemId    the id of the booked room
 * @param bookingId the id of the booking it belongs to
 * @param currency  the currency of all prices
 * @param from      check-in date and time
 * @param to        check-out date and time
 * @param nights    the number of nights
 * @param status    whether the room is cancelled, checked in and checked out
 * @param roomType  the room type and what it includes
 * @param variant   the variant and what it includes
 * @param extras    the extras on the room. Always present, empty if the room has none
 * @param price     the prices of the room and its extras
 */
public record BookingItemResponse(
        @Schema(description = "The id of the booked room")
        UUID itemId,
        @Schema(description = "The id of the booking the room belongs to")
        UUID bookingId,
        @Schema(description = "The currency of all prices", example = "USD")
        String currency,
        @Schema(description = "Check-in", example = "2026-12-05T15:00:00")
        LocalDateTime from,
        @Schema(description = "Check-out", example = "2026-12-08T12:00:00")
        LocalDateTime to,
        @Schema(description = "The number of nights", example = "3")
        int nights,
        Status status,
        RoomType roomType,
        Variant variant,
        @Schema(description = "The extras on the room, sorted by name. Empty if it has none")
        List<Extra> extras,
        Price price
) {
    /**
     * Where the booked room stands.
     *
     * @param cancelled  true if the room is cancelled, on its own or with the whole booking
     * @param checkedIn  true if the guest has checked in
     * @param checkedOut true if the guest has checked out
     */
    @Schema(description = "Where the booked room stands")
    public record Status(
            @Schema(description = "True if the room is cancelled, on its own or with the whole booking")
            boolean cancelled,
            boolean checkedIn,
            boolean checkedOut
    ) {}

    /**
     * The booked room type.
     *
     * @param roomTypeId the id of the room type in the inventory-service
     * @param name       the name of the room type, as booked
     * @param capacity   the number of guests it is for, or null if it could not be fetched
     * @param image      the room type's primary image. Always present
     * @param beds       the beds in the room, or null if they could not be fetched
     * @param includes   the extras included with the room type, or null if they could not be fetched
     */
    @Schema(description = "The booked room type and what it includes")
    public record RoomType(
            UUID roomTypeId,
            @Schema(example = "Double room")
            String name,
            @Schema(description = "The number of guests. Null if it could not be fetched", nullable = true, example = "2")
            Integer capacity,
            ImageResponse image,
            @Schema(description = "The beds in the room. Null if they could not be fetched", nullable = true)
            List<Bed> beds,
            @Schema(description = "The extras included with the room type, sorted by name. Null if they could not be fetched", nullable = true)
            List<Include> includes
    ) {}

    /**
     * The booked variant.
     *
     * @param variantId the id of the variant in the inventory-service
     * @param name      the name of the variant, as booked
     * @param includes  the extras included with the variant, or null if they could not be fetched
     */
    @Schema(description = "The booked variant and what it includes")
    public record Variant(
            UUID variantId,
            @Schema(example = "Breakfast included")
            String name,
            @Schema(description = "The extras included with the variant, sorted by name. Null if they could not be fetched", nullable = true)
            List<Include> includes
    ) {}

    /**
     * A bed type in the room, with the number of beds of that type.
     *
     * @param name     the name of the bed
     * @param width    the width in cm
     * @param length   the length in cm
     * @param capacity the number of guests the bed is for
     * @param amount   the number of beds of this type
     */
    @Schema(description = "A bed type in the room")
    public record Bed(
            @Schema(example = "Queen bed")
            String name,
            @Schema(description = "Width in cm", example = "160")
            int width,
            @Schema(description = "Length in cm", example = "200")
            int length,
            @Schema(description = "The number of guests the bed is for", example = "2")
            int capacity,
            @Schema(description = "The number of beds of this type", example = "1")
            int amount
    ) {}

    /**
     * An extra included with the room type or the variant.
     *
     * @param extraId the id of the extra in the inventory-service
     * @param name    the name of the extra
     * @param amount  how many are included, or null when the amount is not to be shown
     */
    @Schema(description = "An extra included with the room type or the variant")
    public record Include(
            UUID extraId,
            @Schema(example = "Breakfast")
            String name,
            @Schema(description = "How many are included. Null when the amount is not to be shown, e.g. \"Wi-Fi\"", nullable = true, example = "2")
            Integer amount
    ) {}

    /**
     * An extra booked on the room.
     *
     * @param extraId   the id of the extra in the inventory-service. With the itemId it identifies the extra, e.g. to cancel it
     * @param name      the name of the extra
     * @param amount    how many of the extra
     * @param price     the price of this extra for the room's stay, all of them together
     * @param cancelled true if the extra is cancelled, on its own or with the room
     */
    @Schema(description = "An extra booked on the room")
    public record Extra(UUID extraId, String name, int amount, int price, boolean cancelled) {}

    /**
     * The prices of the booked room, as booked.
     *
     * @param room        the room's price for its stay, without extras
     * @param extras      the price of all its extras, cancelled ones included
     * @param total       the room and all its extras
     * @param activeTotal the room and its extras that are not cancelled. 0 if the room is cancelled
     */
    @Schema(description = "The prices of the booked room, as booked")
    public record Price(
            @Schema(description = "The room's price for its stay, without extras", example = "460")
            int room,
            @Schema(description = "The price of all its extras, cancelled ones included", example = "60")
            int extras,
            @Schema(description = "The room and all its extras", example = "520")
            int total,
            @Schema(description = "The room and its extras that are not cancelled. 0 if the room is cancelled", example = "520")
            int activeTotal
    ) {}
}
