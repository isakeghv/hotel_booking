package com.example.bookingserviceproject.model;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A booking with its rooms and extras, as saved or loaded together. Each of
 * them carries its own cancellation ({@code getCancellation()}), loaded in the same query.
 *
 * @param booking the booking
 * @param items   its rooms
 * @param addons  the extras on its rooms
 */
public record BookingDetails(
        Booking booking,
        List<BookingItem> items,
        List<BookingAddon> addons
) {
    /**
     * The price of what is still active: rooms that are not cancelled on their
     * own, and the extras on them that are not cancelled on their own. The
     * booking's own cancellation is not considered. Equals the booking's total
     * price when nothing is cancelled.
     *
     * @return the price of the active rooms and extras
     */
    public int activeAmount(){
        return activeItems().stream().mapToInt(this::activeAmountOf).sum();
    }

    /**
     * @return the rooms that are not cancelled on their own
     */
    public List<BookingItem> activeItems(){
        return items.stream()
                .filter(item -> !item.isCancelledOnItsOwn())
                .toList();
    }

    /**
     * Whether a guest has checked in to a room that is still active. A guest
     * may check in early, before the booking's start time.
     *
     * @return true if a room that is not cancelled on its own is checked in
     */
    public boolean hasCheckedInGuest(){
        return activeItems().stream().anyMatch(BookingItem::isCheckedIn);
    }

    /**
     * Finds one of this booking's rooms.
     *
     * @param itemId the id of the room
     * @return the room, or empty if the booking has no room with this id
     */
    public Optional<BookingItem> findItem(UUID itemId){
        return items.stream()
                .filter(item -> item.getItemId().equals(itemId))
                .findFirst();
    }

    /**
     * The price of one room and its extras that are not cancelled on their own.
     * Extras on the room count as cancelled when the room is, so this is what
     * cancelling the room takes away.
     *
     * @param item a room of this booking
     * @return the room's price plus the prices of its active extras
     */
    public int activeAmountOf(BookingItem item){
        int extras = addons.stream()
                .filter(addon -> addon.getItem().getItemId().equals(item.getItemId())
                        && !addon.isCancelledOnItsOwn())
                .mapToInt(BookingAddon::getPrice)
                .sum();
        return item.getPrice() + extras;
    }
}
