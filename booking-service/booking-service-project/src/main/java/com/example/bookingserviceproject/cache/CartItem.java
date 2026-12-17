package com.example.bookingserviceproject.cache;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * A room in a user's cart in the cache. Contains everything needed to later
 * save it as a {@code booking_items} row, including the names and the price
 * quoted by the inventory-service, so no further calls to inventory are needed.
 *
 * @param itemId         the id of the room in the cart, the same as inventory's itemId
 * @param selectionId    the id of the selection the room was added in: the rooms added by one request
 * @param roomNumber     the room number
 * @param roomTypeId     the id of the room type
 * @param roomTypeName   the name of the room type
 * @param variantId      the id of the chosen variant
 * @param variantName    the name of the chosen variant
 * @param from           check-in date and time
 * @param to             check-out date and time
 * @param nights         the number of nights
 * @param total          the price of the room for the whole stay, in USD
 * @param guestCount     the number of guests in the room, split once when the rooms were added
 * @param includes       what the room type and the variant include, as when the room was added
 */
public record CartItem(
        UUID itemId,
        UUID selectionId,
        int roomNumber,
        UUID roomTypeId,
        String roomTypeName,
        UUID variantId,
        String variantName,
        LocalDateTime from,
        LocalDateTime to,
        int nights,
        int total,
        int guestCount,
        List<Include> includes
) {
    /**
     * Creates the cart item. Rooms stored before includes were added to the
     * cache have none, so a missing list becomes an empty one.
     */
    public CartItem {
        includes = includes == null ? List.of() : includes;
    }

    /**
     * An extra included with the room's room type or variant.
     *
     * @param extraId the id of the extra
     * @param name    the name of the extra
     * @param amount  how many are included, or null when the amount is not to be shown
     */
    public record Include(UUID extraId, String name, Integer amount) {}
}
