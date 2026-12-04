package com.example.dbseeding.models.inventoryModels;


public record VariantIncludes (
        ItemIncludesId id,
        int amount,
        boolean showAmount

) {}
