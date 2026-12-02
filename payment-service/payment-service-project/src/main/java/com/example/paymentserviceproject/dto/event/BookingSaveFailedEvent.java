package com.example.paymentserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Received on {@code payment-booking-save-failed} when a booking was paid but
 * the booking-service could not save it, exactly as the booking-service sends
 * it. The guest has paid and has no booking. Every field is required: an event
 * with a missing field is moved to the dead-letter topic at once. Wrapper types,
 * so a missing value is null and caught by {@code @NotNull}.
 *
 * @param bookingId the booking that was paid
 * @param userId    the user who paid
 * @param amount    the cart's total the booking-service charged; not used: the refund is what the payment charged
 * @param failedAt  when saving the booking failed (UTC)
 */
@Schema(description = "A booking was paid but the booking-service could not save it. The payment-service refunds it in full")
public record BookingSaveFailedEvent(
        @Schema(description = "The booking that was paid, to find its latest payment", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID bookingId,
        @Schema(description = "The customer who paid", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID userId,
        @Schema(description = "The cart's total the booking-service charged, in USD. Not used: the refund is what the payment charged", example = "800", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Integer amount,
        @Schema(description = "When saving the booking failed (UTC)", example = "2026-11-20T09:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Instant failedAt
) {}
