package com.example.dbseeding.data.inventoryData;

import java.util.UUID;

public enum ImageData {
    T1_MAIN(UUID.randomUUID(), "A quiet room with a single bed",  "Single bed room with a desk",             true), // ROOMTYPE1
    T2_MAIN(UUID.randomUUID(), "A spacious room with a sea view", "Double bed room with a balcony",          true), // ROOMTYPE2
    T3_MAIN(UUID.randomUUID(), "A compact room with a bunk bed",  "Room with a bunk bed and a wardrobe",     true), // ROOMTYPE3
    T4_MAIN(UUID.randomUUID(), "A cosy room with a couch",        "Room with a small double bed and a couch", true); // ROOMTYPE4

    private final UUID imageId;
    private final String imageText, altText;
    private final boolean isPrimary;

    ImageData(UUID imageId, String imageText, String altText, boolean isPrimary) {
        this.imageId = imageId;
        this.imageText = imageText;
        this.altText = altText;
        this.isPrimary = isPrimary;
    }

    /**
     * Builds the image row. The file name follows the inventory-service:
     * the image id followed by the file extension, e.g. {@code <uuid>.jpg}.
     *
     * @param roomTypeId    the id of the room type the image belongs to
     * @param fileExtension the extension of the uploaded image, without a dot
     * @return the image as a model, ready to be inserted
     */
    public com.example.dbseeding.models.inventoryModels.ImageData get(UUID roomTypeId, String fileExtension) {
        String fileName = imageId + "." + fileExtension;
        return new com.example.dbseeding.models.inventoryModels.ImageData(imageId, roomTypeId, fileName, imageText, altText, isPrimary);
    }
}
