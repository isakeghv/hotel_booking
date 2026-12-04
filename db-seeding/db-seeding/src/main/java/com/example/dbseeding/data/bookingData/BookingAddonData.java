package com.example.dbseeding.data.bookingData;

import com.example.dbseeding.models.bookingModels.Booking;
import com.example.dbseeding.models.bookingModels.BookingAddon;
import com.example.dbseeding.models.bookingModels.BookingItem;

import java.util.UUID;

public enum BookingAddonData {
    ADDON1(UUID.randomUUID(), "Parking",          1, 210), // ITEM1, PARKING
    ADDON2(UUID.randomUUID(), "Extra pillow",     2, 10),  // ITEM1, EXTRA_PILLOW
    ADDON3(UUID.randomUUID(), "Airport transfer", 1, 50),  // ITEM3, AIRPORT_TRANSFER
    ADDON4(UUID.randomUUID(), "Baby crib",        1, 20),  // ITEM5, BABY_CRIB
    ADDON5(UUID.randomUUID(), "Gym access",       1, 140), // ITEM6, GYM_ACCESS
    ADDON6(UUID.randomUUID(), "Bike rental",      2, 200); // ITEM7, BIKE_RENTAL

    private final UUID addonId;
    private final String name;
    private final int amount;
    private final int price;

    BookingAddonData(UUID addonId, String name, int amount, int price) {
        this.addonId = addonId;
        this.name = name;
        this.amount = amount;
        this.price = price;
    }

    public BookingAddon with(Booking booking, BookingItem item, UUID extraId) {
        return new BookingAddon(addonId, booking, item, extraId, name, amount, price);
    }
}
