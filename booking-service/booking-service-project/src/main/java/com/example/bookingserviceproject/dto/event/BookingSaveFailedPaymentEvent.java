package com.example.bookingserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

/**
 * Sent on {@code payment-booking-save-failed} when a booking was paid but
 * could not be saved, so the payment-service refunds it in full.
 *
 * @param bookingId the booking that was paid, the payment's key
 * @param userId    the user who paid
 * @param amount    the cart's total that was charged. Only a cross-check: the payment-service refunds
 *                  what it actually charged for this booking
 * @param failedAt  when the booking could not be saved (UTC)
 */
@Schema(description = "A booking was paid, but could not be saved. The payment-service refunds it in full, whatever the time")
public record BookingSaveFailedPaymentEvent(
        @Schema(description = "The booking that was paid: the payment's key, and this refund's unique key", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID bookingId,
        @Schema(description = "The customer who paid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId,
        @Schema(description = "The cart's total that was charged, in USD. Only a cross-check: the payment-service refunds what it actually charged", example = "800", requiredMode = Schema.RequiredMode.REQUIRED)
        int amount,
        @Schema(description = "When the booking could not be saved (UTC)", example = "2026-11-20T09:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant failedAt
) {}
