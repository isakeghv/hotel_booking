package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record RoomTypeVariant(
        UUID variantId,
        UUID roomTypeId,
        RoomType roomType,
        String variantName,
        int extraPrice,
        boolean isActive,
        boolean isPriceFixed
) {
}
