package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record Extra(
         UUID extraId,
         String name,
         int price,
         boolean addonPossible,
         boolean isActive,
         boolean isPriceFixed,
         UUID categoryId
) {
}
