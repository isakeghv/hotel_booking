package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public record RoomTypeResponse(
        UUID id,
        int price,
        String name,
        int capacity,
        List<BedInfo> beds,
        List<Image> images,
        @Schema(description = "Extras included with the room type, sorted by name. Inactive extras are left out. Empty if it includes none")
        List<IncludedExtra> includes,
        @Schema(description = "All descriptions of the room type, the main description first, the others sorted by title. Empty if it has none")
        List<DescriptionResponse> descriptions
) {
    /**
     * An extra included with a room type, e.g. breakfast.
     *
     * @param extraId the id of the extra
     * @param name    the name of the extra
     * @param amount  how many of the extra are included, or null when the amount is not to be shown
     */
    @Schema(description = "An extra included with the room type")
    public record IncludedExtra(
            @Schema(description = "Id of the extra")
            UUID extraId,
            @Schema(description = "Name of the extra", example = "Breakfast")
            String name,
            @Schema(description = "How many of the extra are included. Null when the amount is not to be shown, e.g. \"Breakfast\" instead of \"2 × Breakfast\"",
                    nullable = true, example = "2")
            Integer amount
    ) {}

    /**
     * An image belonging to a room type. The primary image is listed first.
     */
    public record Image(
            @Schema(description = "Id of the image, used to make it the primary image")
            UUID imageId,
            String filePath,
            String imageText,
            String altText,
            @Schema(description = "Whether this is the room type's primary image, shown when the room type is listed. Exactly one image is primary")
            boolean primary
    ) {}

    /**
     * A bed type in a room type, with the number of beds of that type.
     */
    public record BedInfo(int width, int height, int capacity, String name, int amount) {}
}
