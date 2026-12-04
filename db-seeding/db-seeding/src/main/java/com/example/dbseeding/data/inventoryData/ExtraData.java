package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.Extra;

import java.util.UUID;

public enum ExtraData {

    // Included in some standard bookings (e.g. standard variant) or in a variant directly
    BREAKFAST(UUID.randomUUID(), "Breakfast", 15, true, true, false),
    HALF_BOARD(UUID.randomUUID(), "Half board", 25, true, true, false),
    FULL_BOARD(UUID.randomUUID(), "Full board", 30, true, true, false),
    PARKING(UUID.randomUUID(), "Parking", 30, true, true, false),
    EV_CHARGING(UUID.randomUUID(), "EV charging", 60, true, true, false),
    EXTRA_PILLOW(UUID.randomUUID(), "Extra pillow", 5, true, true, true),
    EXTRA_BLANKET(UUID.randomUUID(), "Extra blanket", 5, true, true, true),
    BABY_CRIB(UUID.randomUUID(), "Baby crib", 20, true, true, true),
    AIRPORT_TRANSFER(UUID.randomUUID(), "Airport transfer", 50, true, true, true),
    SPA_ACCESS(UUID.randomUUID(), "Spa access", 30, true, true, false),
    GYM_ACCESS(UUID.randomUUID(), "Gym access", 10, true, true, false),
    SAUNA(UUID.randomUUID(), "Sauna", 150, true, true, false),
    POOL_ACCESS(UUID.randomUUID(), "Pool access", 0, true, true, false),
    LAUNDRY_SERVICE(UUID.randomUUID(), "Laundry service", 10, true, true, true),
    BIKE_RENTAL(UUID.randomUUID(), "Bike rental", 25, true, true, false),
    WELCOME_PACKAGE(UUID.randomUUID(), "Welcome package", 60, true, true, true),
    CITY_VIEW(UUID.randomUUID(), "City view", 0, false, true, true),
    WIFI(UUID.randomUUID(), "Wi-Fi", 0, false, true, true),


    //Should only be included in some rooms-types, or a variant of a room-type
    SEA_VIEW(UUID.randomUUID(), "Sea view", 0, false, true, true),

    //The below items should be included in all rooms
    ROOM_SERVICE(UUID.randomUUID(), "Room service", 0, false, true, true),
    MINIBAR(UUID.randomUUID(), "Minibar", 0, false, true, true),
    TABLE(UUID.randomUUID(), "Table", 0, false, true, true),
    COUCH(UUID.randomUUID(), "Couch", 0, false, true, true),
    NIGHT_STAND(UUID.randomUUID(), "Night stand", 0, false, true, true),
    HAIR_DRYER(UUID.randomUUID(), "Hair dryer", 0, false, true, true),
    SHOWER(UUID.randomUUID(), "Shower", 0, false, true, true),
    BATHROOM(UUID.randomUUID(), "Private bathroom", 0, false, true, true),
    BALCONY(UUID.randomUUID(), "Balcony", 0, false, true, true),
    WARDROBE(UUID.randomUUID(), "Wardrobe", 0, false, true, true),
    AIR_CONDITION(UUID.randomUUID(), "Air condition", 0, true, true, true);

    private final UUID extraId;
    private final String name;
    private final int price;
    private final boolean addonPossible;
    private final boolean isActive;
    private final boolean isPriceFixed;

    ExtraData(
            UUID extraId,
            String name,
            int price,
            boolean addonPossible,
            boolean isActive,
            boolean isPriceFixed
    ) {
        this.extraId = extraId;
        this.name = name;
        this.price = price;
        this.addonPossible = addonPossible;
        this.isActive = isActive;
        this.isPriceFixed = isPriceFixed;
    }

    public Extra get() {
        return new Extra(extraId, name, price, addonPossible, isActive, isPriceFixed);
    }
}
