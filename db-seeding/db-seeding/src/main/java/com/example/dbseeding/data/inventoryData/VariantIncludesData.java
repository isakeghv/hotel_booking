package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.ItemIncludesId;
import com.example.dbseeding.models.inventoryModels.VariantIncludes;

import java.util.UUID;

public enum VariantIncludesData {
    T1_BREAKFAST_BREAKFAST  (1, false), // T1_BREAKFAST  + BREAKFAST
    T2_HALF_BOARD_HALF_BOARD(1, false), // T2_HALF_BOARD + HALF_BOARD
    T3_SPA_SPA_ACCESS       (1, false), // T3_SPA        + SPA_ACCESS
    T4_FULL_BOARD_FULL_BOARD(1, false); // T4_FULL_BOARD + FULL_BOARD

    private final int amount;
    private final boolean showAmount;

    VariantIncludesData(int amount, boolean showAmount) {
        this.amount = amount;
        this.showAmount = showAmount;
    }

    public VariantIncludes get(UUID variantId, UUID extraId) {
        ItemIncludesId id = new ItemIncludesId(variantId, extraId);
        return new VariantIncludes(id, amount, showAmount);
    }
}
