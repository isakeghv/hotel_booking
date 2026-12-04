package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.RoomType;
import com.example.dbseeding.models.inventoryModels.RoomTypeVariant;

import java.util.UUID;

public enum RoomTypeVariantData {
    // ROOMTYPE1
    T1_STANDARD  (UUID.randomUUID(), "Standard",           0,  true, true),
    T1_BREAKFAST (UUID.randomUUID(), "Breakfast included", 15, true, false),
    // ROOMTYPE2
    T2_STANDARD  (UUID.randomUUID(), "Standard",           0,  true, true),
    T2_HALF_BOARD(UUID.randomUUID(), "Half board",         25, true, false),
    // ROOMTYPE3
    T3_STANDARD  (UUID.randomUUID(), "Standard",           0,  true, true),
    T3_SPA       (UUID.randomUUID(), "Spa package",        50, true, true),
    // ROOMTYPE4
    T4_STANDARD  (UUID.randomUUID(), "Standard",           0,  true, true),
    T4_FULL_BOARD(UUID.randomUUID(), "Full board",         30, true, false);

    private final UUID variantId;
    private final String variantName;
    private final int extraPrice;
    private final boolean isActive;
    private final boolean isPriceFixed;

    RoomTypeVariantData(UUID variantId, String variantName, int extraPrice, boolean isActive, boolean isPriceFixed) {
        this.variantId = variantId;
        this.variantName = variantName;
        this.extraPrice = extraPrice;
        this.isActive = isActive;
        this.isPriceFixed = isPriceFixed;
    }

    public RoomTypeVariant get(RoomType roomType) {
        return new RoomTypeVariant(variantId, roomType.roomTypeId(), roomType, variantName, extraPrice, isActive, isPriceFixed);
    }
}
