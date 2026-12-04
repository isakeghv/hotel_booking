package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.ItemIncludesId;
import com.example.dbseeding.models.inventoryModels.RoomIncludes;

import java.util.UUID;

public enum RoomIncludesData {
    // ROOMTYPE1
    T1_WIFI       (1, false),
    T1_BATHROOM   (1, false),
    T1_NIGHT_STAND(1, true),
    T1_CITY_VIEW  (1, false),
    // ROOMTYPE2
    T2_WIFI       (1, false),
    T2_BATHROOM   (1, false),
    T2_NIGHT_STAND(2, true),
    T2_SEA_VIEW   (1, false),
    T2_BALCONY    (1, false),
    // ROOMTYPE3
    T3_WIFI       (1, false),
    T3_BATHROOM   (1, false),
    T3_NIGHT_STAND(1, true),
    T3_WARDROBE   (1, false),
    // ROOMTYPE4
    T4_WIFI       (1, false),
    T4_BATHROOM   (1, false),
    T4_NIGHT_STAND(1, true),
    T4_COUCH      (1, false);

    private final int amount;
    private final boolean showAmount;

    RoomIncludesData(int amount, boolean showAmount) {
        this.amount = amount;
        this.showAmount = showAmount;
    }

    public RoomIncludes get(UUID roomTypeId, UUID extraId) {
        ItemIncludesId id = new ItemIncludesId(roomTypeId, extraId);
        return new RoomIncludes(id, amount, showAmount);
    }
}
