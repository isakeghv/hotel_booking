package com.example.dbseeding.models.bookingModels;

import java.util.UUID;

public record BookingAddon(

        UUID addonId,
        Booking booking,
        BookingItem item,
        UUID extraId,
        String name,
        int amount,
        int price
) {
}
