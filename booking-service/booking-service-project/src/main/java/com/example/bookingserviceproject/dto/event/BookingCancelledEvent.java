package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * Sent on {@code booking-cancelled} when a paid booking is cancelled. Inventory
 * deletes the booked periods of these rooms, so they are free again. The field
 * names must match inventory's event record.
 *
 * @param itemIds the ids of the booking's rooms, the same ids inventory returned when they were reserved
 */
@Schema(description = "Rooms of a paid booking were cancelled: all of them, or one. Inventory frees them")
public record BookingCancelledEvent(
        @ArraySchema(
                arraySchema = @Schema(description = "Item ids of the cancelled rooms, as returned by inventory when they were reserved", requiredMode = Schema.RequiredMode.REQUIRED),
                schema = @Schema(example = "7c9e6679-7425-40de-944b-e07fc1f90ae7"))
        List<UUID> itemIds
) {}
