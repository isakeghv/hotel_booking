package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.ItemIncludesId;
import com.example.dbseeding.models.inventoryModels.RoomBed;

import java.util.UUID;

public enum RoomBedData {
    T1_BED(1), // ROOMTYPE1 + BED3 (Single bed)
    T2_BED(1), // ROOMTYPE2 + BED1 (Double bed - large)
    T3_BED(1), // ROOMTYPE3 + BED2 (Bunk bed)
    T4_BED(1); // ROOMTYPE4 + BED4 (Double bed - small)

    private final int amount;

    RoomBedData(int amount) {
        this.amount = amount;
    }

    public RoomBed get(UUID roomTypeId, UUID bedId) {
        ItemIncludesId id = new ItemIncludesId(roomTypeId, bedId);
        return new RoomBed(id, amount);
    }
}
