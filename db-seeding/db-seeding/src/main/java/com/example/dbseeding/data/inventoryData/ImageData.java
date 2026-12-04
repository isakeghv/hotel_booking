package com.example.dbseeding.data.inventoryData;

import java.util.UUID;

public enum ImageData {
    T1_MAIN(UUID.randomUUID(), "single-room-1.jpg", "A quiet room with a single bed",  "Single bed room with a desk",             true), // ROOMTYPE1
    T2_MAIN(UUID.randomUUID(), "double-room-1.jpg", "A spacious room with a sea view", "Double bed room with a balcony",          true), // ROOMTYPE2
    T3_MAIN(UUID.randomUUID(), "single-room-2.jpg", "A compact room with a bunk bed",  "Room with a bunk bed and a wardrobe",     true), // ROOMTYPE3
    T4_MAIN(UUID.randomUUID(), "single-room-3.jpg", "A cosy room with a couch",        "Room with a small double bed and a couch", true); // ROOMTYPE4

    private final UUID imageId;
    private final String fileName, imageText, altText;
    private final boolean isPrimary;

    ImageData(UUID imageId, String fileName, String imageText, String altText, boolean isPrimary) {
        this.imageId = imageId;
        this.fileName = fileName;
        this.imageText = imageText;
        this.altText = altText;
        this.isPrimary = isPrimary;
    }

    public com.example.dbseeding.models.inventoryModels.ImageData get(UUID roomTypeId) {
        return new com.example.dbseeding.models.inventoryModels.ImageData(imageId, roomTypeId, fileName, imageText, altText, isPrimary);
    }
}
