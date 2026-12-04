package com.example.dbseeding.models.inventoryModels;

import java.io.Serializable;
import java.util.UUID;

public class ItemIncludesId implements Serializable {
    private final UUID itemId;
    private final UUID includedItemId;

    public ItemIncludesId(UUID itemId, UUID includedItemId){
        this.itemId = itemId;
        this.includedItemId = includedItemId;
    }

    public UUID getIncludedItemId() {
        return includedItemId;
    }

    public UUID getItemId() {
        return itemId;
    }
}
