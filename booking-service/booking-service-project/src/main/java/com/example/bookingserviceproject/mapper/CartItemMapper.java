package com.example.bookingserviceproject.mapper;

import com.example.bookingserviceproject.cache.CartItem;
import com.example.bookingserviceproject.dto.inventory.InventoryReservation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Converts rooms held by the inventory-service into {@link CartItem}s for the booking cache.
 */
@Component
public class CartItemMapper {

    /**
     * Converts a room held by the inventory-service to an item in the cart.
     *
     * @param room        the held room
     * @param reservation the reservation it belongs to, with the room type, variant and dates
     * @param selectionId the id of the selection the room is added in
     * @param guestCount  the number of guests in the room
     * @return the cart item
     */
    public CartItem toCartItem(InventoryReservation.Room room, InventoryReservation reservation, UUID selectionId, int guestCount){
        List<CartItem.Include> includes = toIncludes(reservation.includes());
        return new CartItem(
                room.itemId(),
                selectionId,
                room.roomNumber(),
                reservation.roomType().roomTypeId(),
                reservation.roomType().name(),
                reservation.variant().variantId(),
                reservation.variant().name(),
                reservation.from(),
                reservation.to(),
                reservation.nights(),
                room.total(),
                guestCount,
                includes);
    }

    /**
     * Converts what inventory says the room type and the variant include.
     *
     * @param includes the included extras, or null if inventory sent none
     * @return the included extras, empty if there are none
     */
    private List<CartItem.Include> toIncludes(List<InventoryReservation.Include> includes){
        if (includes == null) return List.of();
        return includes.stream()
                .map(include -> new CartItem.Include(include.extraId(), include.name(), include.amount()))
                .toList();
    }
}
