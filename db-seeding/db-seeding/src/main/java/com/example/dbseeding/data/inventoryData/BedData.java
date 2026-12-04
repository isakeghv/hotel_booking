package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.Bed;

import java.util.UUID;

public enum BedData {
    BED1(UUID.randomUUID(), 180, 200, 2, "Double bed - large"),
    BED2(UUID.randomUUID(), 90, 200, 2, "Bunk bed"),
    BED3(UUID.randomUUID(), 90, 200, 1, "Single bed"),
    BED4(UUID.randomUUID(), 140, 150, 2, "Double bed - small");

    private final UUID bedId;
    private final int width;
    private final int height;
    private final int capacity;
    private final String name;

    BedData(
            UUID bedId,
            int width,
            int height,
            int capacity,
            String name
    ) {
        this.bedId = bedId;
        this.width = width;
        this.height = height;
        this.capacity = capacity;
        this.name = name;
    }

    public Bed get() {
        return new Bed(bedId, width, height, capacity, name);
    }
}
