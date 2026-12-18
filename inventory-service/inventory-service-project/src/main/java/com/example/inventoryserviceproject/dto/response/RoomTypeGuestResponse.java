package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * A room type as shown to guests in the list of all room types. Only active
 * room types are listed, so whether it is active is left out.
 *
 * @param roomTypeId    the id of the room type
 * @param name          the name of the room type
 * @param capacity      how many people one room of this type sleeps
 * @param pricePerNight the room type's price per night, without a variant
 * @param image         the room type's primary image, or null if it has none
 * @param currency      the currency of the price, e.g. "USD"
 */
@Schema(description = "An active room type, as listed to guests")
public record RoomTypeGuestResponse(
        @Schema(description = "Id of the room type")
        UUID roomTypeId,
        @Schema(description = "Name of the room type", example = "Deluxe Double")
        String name,
        @Schema(description = "How many people one room of this type sleeps, calculated from its beds", example = "2")
        int capacity,
        @Schema(description = "Price per night for one room, without a variant", example = "120")
        int pricePerNight,
        @Schema(description = "The primary image of the room type. Null if it has none", nullable = true)
        PrimaryImage image,
        @Schema(description = "Currency of the price", example = "USD")
        String currency
) {
    /**
     * The primary image of the room type.
     *
     * @param filePath the URL of the image file
     * @param altText  the text describing the image
     */
    public record PrimaryImage(
            @Schema(description = "URL of the image file", example = "/api/images/3fa85f64-5717-4562-b3fc-2c963f66afa6.png")
            String filePath,
            @Schema(description = "Alternative text describing the image", example = "Double room with a view of the sea")
            String altText
    ) {}
}
