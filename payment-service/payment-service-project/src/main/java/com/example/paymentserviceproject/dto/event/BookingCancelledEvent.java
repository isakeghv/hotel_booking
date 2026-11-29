package com.example.paymentserviceproject.dto.event;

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
public record BookingCancelledEvent(
        @NotNull UUID bookingId,
        @NotNull UUID userId,
        // Nothing to refund when 0
        @NotNull @Positive Integer amount,
        @NotNull LocalDateTime startTime,
        @NotNull Instant cancelledAt,
        @NotNull Boolean ignoreRefundDeadline
) {}
