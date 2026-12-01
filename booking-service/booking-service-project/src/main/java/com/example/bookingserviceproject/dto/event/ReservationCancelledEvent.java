package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Sent on {@code reservation-cancelled} when the user empties the cart before
 * paying. Inventory releases all rooms and deletes its cart. The field names
 * must match inventory's event record.
 *
 * @param userId the id of the user whose cart was emptied
 */
@Schema(description = "A user emptied their cart before paying. Inventory releases all its rooms and deletes its cart")
public record ReservationCancelledEvent(
        @Schema(description = "Id of the user whose cart was emptied", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId
) {}
