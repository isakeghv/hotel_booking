package com.example.bookingserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * The user's cart. Only contains what the user needs to see and act on: room
 * numbers, the bookingId and the inventory ids of room types and variants are
 * left out. The itemId is included, as it is used to remove a room and to add
 * extras to it, and so is the selectionId, used to add an extra to all rooms of a selection.
 *
 * @param expiresAt when the cart expires (UTC), or null if the cart is empty
 * @param currency  the currency of all prices
 * @param items     the rooms in the cart
 * @param total     the price of everything in the cart, in whole units of the currency
 */
public record CartResponse(
        @Schema(description = "When the cart expires (UTC). Null if the cart is empty")
        Instant expiresAt,
        @Schema(description = "The currency of all prices", example = "USD")
        String currency,
        @Schema(description = "The rooms in the cart. Empty if the cart is empty")
        List<Item> items,
        @Schema(description = "The price of everything in the cart", example = "1040")
        int total
) {
    /**
     * One room in the cart.
     *
     * @param itemId      the id of the room in the cart
     * @param selectionId the id of the selection the room was added in, used to add an extra to all its rooms
     * @param guests      the number of guests in the room
     * @param roomType    the name of the room type
     * @param variant     the name of the chosen variant
     * @param from        check-in date and time
     * @param to          check-out date and time
     * @param nights      the number of nights
     * @param total       the price of the room for the whole stay, without extras
     * @param includes    what the room type and the variant include. Always present, empty if nothing
     * @param extras      the extras added to this room. Always present, empty if the room has none
     */
    @Schema(description = "A room in the cart, with its extras")
    public record Item(
            UUID itemId,
            UUID selectionId,
            @Schema(description = "The number of guests in the room", example = "2")
            int guests,
            String roomType,
            String variant,
            LocalDateTime from,
            LocalDateTime to,
            int nights,
            int total,
            @Schema(description = "What the room type and the variant include, sorted by name. Empty if nothing")
            List<Include> includes,
            List<Extra> extras
    ) {}

    /**
     * An extra included with the room's room type or variant.
     *
     * @param extraId the id of the extra
     * @param name    the name of the extra
     * @param amount  how many are included, or null when the amount is not to be shown
     */
    @Schema(description = "An extra included with the room")
    public record Include(
            UUID extraId,
            @Schema(description = "The name of the extra", example = "Breakfast")
            String name,
            @Schema(description = "How many are included. Null when the amount is not to be shown, e.g. \"Breakfast\" instead of \"2 × Breakfast\"",
                    nullable = true, example = "2")
            Integer amount
    ) {}

    /**
     * One extra added to a room in the cart.
     *
     * @param extraId the id of the extra, used to add more of it or remove it
     * @param name    the name of the extra
     * @param amount  how many of the extra are added
     * @param total   the price of the extra for the whole stay
     */
    @Schema(description = "An extra on a room in the cart")
    public record Extra(
            UUID extraId,
            String name,
            int amount,
            int total
    ) {}
}
