package com.example.bookingserviceproject.dto.event;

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
public record BookingSaveFailedPaymentEvent(
        UUID bookingId,
        UUID userId,
        int amount,
        Instant failedAt
) {}
