package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Sent on {@code reservation-confirmed} when the user's booking is paid and
 * saved. Inventory stores every room in the user's cart as booked, and deletes
 * its cart. The field names must match inventory's event record.
 *
 * @param userId the id of the user whose booking was confirmed
 */
@Schema(description = "A user's booking is paid and saved. Inventory stores every room in the user's cart as booked, and deletes its cart")
public record ReservationConfirmedEvent(
        @Schema(description = "Id of the user whose booking was confirmed", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId
) {}
