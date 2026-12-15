package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record ExtraCategory(
        UUID categoryId,
        String category
) {
}
