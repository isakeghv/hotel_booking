package com.example.bookingserviceproject.dto.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

/**
 * A room type, as returned by {@code GET /inventory/roomtypes/{roomTypeId}}.
 * Only the fields a booked room's details show are read.
 *
 * @param capacity the number of guests the room type is for
 * @param beds     the beds in the room type
 * @param images   the room type's images, the primary image first
 * @param includes the extras included with the room type, sorted by name by inventory
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InventoryRoomType(int capacity, List<Bed> beds, List<Image> images, List<Include> includes) {

    /**
     * A bed type in the room type, with the number of beds of that type.
     *
     * @param name     the name of the bed, e.g. "Queen bed"
     * @param width    the width in cm
     * @param height   the length in cm
     * @param capacity the number of guests the bed is for
     * @param amount   the number of beds of this type
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Bed(String name, int width, int height, int capacity, int amount) {}

    /**
     * An image of the room type.
     *
     * @param filePath the URL of the image
     * @param altText  the text describing the image
     * @param primary  true for the room type's primary image
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Image(String filePath, String altText, boolean primary) {}

    /**
     * An extra included with the room type.
     *
     * @param extraId the id of the extra
     * @param name    the name of the extra
     * @param amount  how many are included, or null when the amount is not to be shown
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Include(UUID extraId, String name, Integer amount) {}

    /**
     * The body of inventory's response: {@code {"room": {...}}}.
     *
     * @param room the room type
     */
    public record Result(InventoryRoomType room) {}
}
