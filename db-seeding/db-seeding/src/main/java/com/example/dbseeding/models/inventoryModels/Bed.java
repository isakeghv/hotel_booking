package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record Bed(
        UUID bedId,
        int width,
        int height,
        int capacity,
        String name
) {
}
