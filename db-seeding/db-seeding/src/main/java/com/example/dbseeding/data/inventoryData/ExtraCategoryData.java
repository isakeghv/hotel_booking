package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.ExtraCategory;

import java.util.UUID;

/**
 * The categories the extras are grouped by.
 */
public enum ExtraCategoryData {
    FOOD_AND_DRINK(UUID.randomUUID(), "Food & drink"),
    TRANSPORT(UUID.randomUUID(), "Transport & parking"),
    WELLNESS(UUID.randomUUID(), "Wellness"),
    COMFORT(UUID.randomUUID(), "Comfort"),
    SERVICES(UUID.randomUUID(), "Services"),
    ROOM_FEATURES(UUID.randomUUID(), "Room features");

    private final UUID categoryId;
    private final String category;

    ExtraCategoryData(UUID categoryId, String category) {
        this.categoryId = categoryId;
        this.category = category;
    }

    /**
     * @return the id of the category, used by the extras that belong to it
     */
    public UUID getCategoryId() {
        return categoryId;
    }

    /**
     * @return the category as a model, ready to be inserted
     */
    public ExtraCategory get() {
        return new ExtraCategory(categoryId, category);
    }
}
