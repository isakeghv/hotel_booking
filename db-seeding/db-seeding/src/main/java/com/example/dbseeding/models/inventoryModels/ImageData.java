package com.example.dbseeding.models.inventoryModels;

import java.util.UUID;

public record ImageData(
        UUID imageId,
        UUID roomTypeId,
        String fileName,
        String imageText,
        String altText,
        boolean isPrimary
) {
}
