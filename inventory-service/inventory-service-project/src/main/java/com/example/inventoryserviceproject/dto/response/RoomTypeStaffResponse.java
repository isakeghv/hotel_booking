package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * A room type as shown to staff in the list of all room types, active or not.
 *
 * @param roomTypeId    the id of the room type
 * @param name          the name of the room type
 * @param capacity      how many people one room of this type sleeps
 * @param pricePerNight the room type's price per night, without a variant
 * @param image         the room type's primary image, or null if it has none
 * @param currency      the currency of the price, e.g. "USD"
 * @param active        whether the room type is active
 */
@Schema(description = "A room type, active or not, as listed to staff")
public record RoomTypeStaffResponse(
        @Schema(description = "Id of the room type")
        UUID roomTypeId,
        @Schema(description = "Name of the room type", example = "Deluxe Double")
        String name,
        @Schema(description = "How many people one room of this type sleeps, calculated from its beds", example = "2")
        int capacity,
        @Schema(description = "Price per night for one room, without a variant", example = "120")
        int pricePerNight,
        @Schema(description = "The primary image of the room type. Null if it has none", nullable = true)
        PrimaryImageInfo image,
        @Schema(description = "Currency of the price", example = "USD")
        String currency,
        @Schema(description = "Whether the room type is active. Inactive room types are not shown to guests or booked")
        boolean active
) {}
