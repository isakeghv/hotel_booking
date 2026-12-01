package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Sent on {@code payment-addon-cancelled} when one extra on a room of a paid
 * booking is cancelled, so the payment-service decides whether to refund it
 * (the 48 h rule, the same for everyone). See payment-service-notes.md.
 *
 * @param bookingId            the booking the extra belongs to, to find the payment
 * @param addonId              the cancelled extra ({@code booking_addons.addon_id}). The payment-service's key
 * @param userId               the user who booked
 * @param amount               what to refund at most: the extra's price for the room
 * @param startTime            when the booking starts (local hotel time), for the 48 h rule
 * @param cancelledAt          when the booking-service cancelled it (UTC). The rule is applied at this time,
 *                             so a slow delivery never costs the user a refund
 * @param ignoreRefundDeadline true to refund regardless of the 48 h rule, as long as the booking has not
 *                             started. Always false when the customer cancels
 */
@Schema(description = "One extra on a room of a paid booking was cancelled. The payment-service decides whether to refund it")
public record AddonCancelledPaymentEvent(
        @Schema(description = "The booking the extra belongs to, to find the payment", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID bookingId,
        @Schema(description = "The cancelled extra on the room: this cancellation's unique key, as an extra can only be cancelled once", example = "1f3a5b7c-9d2e-4f60-8a1b-3c5d7e9f0a2b", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID addonId,
        @Schema(description = "The customer who booked and paid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId,
        @Schema(description = "What to refund at most, in USD: the extra's price for the room", example = "45", requiredMode = Schema.RequiredMode.REQUIRED)
        int amount,
        @Schema(description = "When the booking starts: its earliest check-in, local hotel time. For the 48-hour rule", example = "2026-12-05T15:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime startTime,
        @Schema(description = "When the booking-service cancelled it (UTC). The 48-hour rule is applied at this time, not when the event is read", example = "2026-11-20T09:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant cancelledAt,
        @Schema(description = "Always false: only customers cancel single rooms and extras. Kept so all cancellation events have the same shape", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean ignoreRefundDeadline
) {}
