package com.example.paymentserviceproject.dto.event;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Received on {@code payment-booking-cancelled} when a paid booking was cancelled,
 * exactly as the booking-service sends it. Every field is required: an event
 * with a missing or invalid field is moved to the dead-letter topic at once.
 * Wrapper types, so a missing value is null and caught by {@code @NotNull},
 * instead of silently becoming 0 or false.
 *
 * @param bookingId            the cancelled booking
 * @param userId               the user who booked, also when staff cancelled
 * @param amount               what to refund at most: the rooms and extras that were still active
 * @param startTime            when the booking starts (local hotel time), for the 48 h rule
 * @param cancelledAt          when the booking was cancelled (UTC). The 48 h rule is applied at this time
 * @param ignoreRefundDeadline true if staff asked to refund regardless of the 48 h rule
 */
@Schema(description = "A paid booking was cancelled as a whole. The payment-service decides whether to refund it")
public record BookingCancelledEvent(
        @Schema(description = "The cancelled booking, to find its latest payment", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID bookingId,
        @Schema(description = "The customer who booked and paid, also when staff cancelled", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull UUID userId,
        // Nothing to refund when 0
        @Schema(description = "What to refund at most, in USD: the rooms and extras that were still active. Above 0", example = "500", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Positive Integer amount,
        @Schema(description = "When the booking starts: its earliest check-in, local hotel time. For the 48-hour rule", example = "2026-12-05T15:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull LocalDateTime startTime,
        @Schema(description = "When the booking-service cancelled it (UTC). The 48-hour rule is applied at this time, not when the event is read", example = "2026-11-20T09:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Instant cancelledAt,
        @Schema(description = "True if staff asked to refund regardless of the 48-hour rule. Applies only if the booking had not started", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Boolean ignoreRefundDeadline
) {}
