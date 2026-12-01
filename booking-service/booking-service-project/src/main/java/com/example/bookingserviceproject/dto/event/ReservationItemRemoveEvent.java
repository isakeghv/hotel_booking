package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Sent on {@code reservation-item-remove} when the user removes one room from
 * the cart. Inventory releases the room, and deletes its cart if it was the
 * last one. The field names must match inventory's event record.
 *
 * @param userId the id of the user whose cart the room is removed from
 * @param itemId the id of the removed room in the cart
 */
@Schema(description = "A user removed one room from their cart before paying. Inventory releases that room")
public record ReservationItemRemoveEvent(
        @Schema(description = "Id of the user whose cart the room is removed from", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId,
        @Schema(description = "Id of the cart item, as returned by inventory when the room was reserved", example = "7c9e6679-7425-40de-944b-e07fc1f90ae7", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID itemId
) {}
