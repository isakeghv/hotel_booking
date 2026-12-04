package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record Room(
        UUID roomId,
        UUID roomTypeId,
        int roomNumber,
        boolean isActive
) {
}
