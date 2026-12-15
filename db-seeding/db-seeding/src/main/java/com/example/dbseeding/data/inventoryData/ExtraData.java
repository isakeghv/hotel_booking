package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.Extra;

import java.util.UUID;

import static com.example.dbseeding.data.inventoryData.ExtraCategoryData.*;

public enum ExtraData {

    // Included in some standard bookings (e.g. standard variant) or in a variant directly
    BREAKFAST(UUID.randomUUID(), "Breakfast", 15, true, true, false, FOOD_AND_DRINK),
    HALF_BOARD(UUID.randomUUID(), "Half board", 25, true, true, false, FOOD_AND_DRINK),
    FULL_BOARD(UUID.randomUUID(), "Full board", 30, true, true, false, FOOD_AND_DRINK),
    PARKING(UUID.randomUUID(), "Parking", 30, true, true, false, TRANSPORT),
    EV_CHARGING(UUID.randomUUID(), "EV charging", 60, true, true, false, TRANSPORT),
    EXTRA_PILLOW(UUID.randomUUID(), "Extra pillow", 5, true, true, true, COMFORT),
    EXTRA_BLANKET(UUID.randomUUID(), "Extra blanket", 5, true, true, true, COMFORT),
    BABY_CRIB(UUID.randomUUID(), "Baby crib", 20, true, true, true, COMFORT),
    AIRPORT_TRANSFER(UUID.randomUUID(), "Airport transfer", 50, true, true, true, TRANSPORT),
    SPA_ACCESS(UUID.randomUUID(), "Spa access", 30, true, true, false, WELLNESS),
    GYM_ACCESS(UUID.randomUUID(), "Gym access", 10, true, true, false, WELLNESS),
    SAUNA(UUID.randomUUID(), "Sauna", 150, true, true, false, WELLNESS),
    POOL_ACCESS(UUID.randomUUID(), "Pool access", 0, true, true, false, WELLNESS),
    LAUNDRY_SERVICE(UUID.randomUUID(), "Laundry service", 10, true, true, true, SERVICES),
    BIKE_RENTAL(UUID.randomUUID(), "Bike rental", 25, true, true, false, TRANSPORT),
    WELCOME_PACKAGE(UUID.randomUUID(), "Welcome package", 60, true, true, true, FOOD_AND_DRINK),
    CITY_VIEW(UUID.randomUUID(), "City view", 0, false, true, true, ROOM_FEATURES),
    WIFI(UUID.randomUUID(), "Wi-Fi", 0, false, true, true, SERVICES),


    //Should only be included in some rooms-types, or a variant of a room-type
    SEA_VIEW(UUID.randomUUID(), "Sea view", 0, false, true, true, ROOM_FEATURES),

    //The below items should be included in all rooms
    ROOM_SERVICE(UUID.randomUUID(), "Room service", 0, false, true, true, SERVICES),
    MINIBAR(UUID.randomUUID(), "Minibar", 0, false, true, true, FOOD_AND_DRINK),
    TABLE(UUID.randomUUID(), "Table", 0, false, true, true, ROOM_FEATURES),
    COUCH(UUID.randomUUID(), "Couch", 0, false, true, true, ROOM_FEATURES),
    NIGHT_STAND(UUID.randomUUID(), "Night stand", 0, false, true, true, ROOM_FEATURES),
    HAIR_DRYER(UUID.randomUUID(), "Hair dryer", 0, false, true, true, ROOM_FEATURES),
    SHOWER(UUID.randomUUID(), "Shower", 0, false, true, true, ROOM_FEATURES),
    BATHROOM(UUID.randomUUID(), "Private bathroom", 0, false, true, true, ROOM_FEATURES),
    BALCONY(UUID.randomUUID(), "Balcony", 0, false, true, true, ROOM_FEATURES),
    WARDROBE(UUID.randomUUID(), "Wardrobe", 0, false, true, true, ROOM_FEATURES),
    AIR_CONDITION(UUID.randomUUID(), "Air condition", 0, true, true, true, COMFORT);

    private final UUID extraId;
    private final String name;
    private final int price;
    private final boolean addonPossible;
    private final boolean isActive;
    private final boolean isPriceFixed;
    private final ExtraCategoryData category;

    ExtraData(
            UUID extraId,
            String name,
            int price,
            boolean addonPossible,
            boolean isActive,
            boolean isPriceFixed,
            ExtraCategoryData category
    ) {
        this.extraId = extraId;
        this.name = name;
        this.price = price;
        this.addonPossible = addonPossible;
        this.isActive = isActive;
        this.isPriceFixed = isPriceFixed;
        this.category = category;
    }

    public Extra get() {
        return new Extra(extraId, name, price, addonPossible, isActive, isPriceFixed, category.getCategoryId());
    }
}
