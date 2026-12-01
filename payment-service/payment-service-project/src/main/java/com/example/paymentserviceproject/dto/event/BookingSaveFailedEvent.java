package com.example.paymentserviceproject.dto.event;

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
public record BookingSaveFailedEvent(
        @NotNull UUID bookingId,
        @NotNull UUID userId,
        @NotNull Integer amount,
        @NotNull Instant failedAt
) {}
