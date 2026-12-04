package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record RoomType(
        UUID roomTypeId,
         int roomPrice,
         String name,
         boolean isActive
) {
}
