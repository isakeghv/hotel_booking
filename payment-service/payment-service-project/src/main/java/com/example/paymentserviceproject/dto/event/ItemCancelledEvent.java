package com.example.paymentserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Received on {@code payment-item-cancelled} when one room of a paid booking was
 * cancelled, exactly as the booking-service sends it. One event covers the room
 * and its extras. Every field is required: an event with a missing or invalid
 * field is moved to the dead-letter topic at once. Wrapper types, so a missing
 * value is null and caught by {@code @NotNull}, instead of silently becoming 0
 * or false.
 *
 * @param bookingId            the booking the room belongs to
 * @param itemId               the cancelled room
 * @param userId               the user who booked
 * @param amount               what to refund at most: the room's price plus its extras still active
 * @param startTime            when the booking starts (local hotel time), for the 48 h rule
 * @param cancelledAt          when the room was cancelled (UTC). The 48 h rule is applied at this time
 * @param ignoreRefundDeadline true if staff asked to refund regardless of the 48 h rule
 */
@Schema(description = "One room of a paid booking was cancelled, with its extras. The payment-service decides whether to refund it")
public record ItemCancelledEvent(
        @Schema(description = "The booking the room belongs to, to find its latest payment", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID bookingId,
        @Schema(description = "The cancelled room: a room can only be cancelled once", example = "7c9e6679-7425-40de-944b-e07fc1f90ae7", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID itemId,
        @Schema(description = "The customer who booked and paid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID userId,
        // Nothing to refund when 0
        @Schema(description = "What to refund at most, in USD: the room's price plus its extras still active. Above 0", example = "300", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Positive Integer amount,
        @Schema(description = "When the booking starts: its earliest check-in, local hotel time. For the 48-hour rule", example = "2026-12-05T15:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull LocalDateTime startTime,
        @Schema(description = "When the booking-service cancelled it (UTC). The 48-hour rule is applied at this time, not when the event is read", example = "2026-11-20T09:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Instant cancelledAt,
        @Schema(description = "True if staff asked to refund regardless of the 48-hour rule. Always false today: only customers cancel single rooms", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Boolean ignoreRefundDeadline
) implements PartCancelledEvent {

    /**
     * @return the room's id: the part of the booking that was cancelled
     */
    @Override
    public UUID partId(){
        return itemId;
    }
}
