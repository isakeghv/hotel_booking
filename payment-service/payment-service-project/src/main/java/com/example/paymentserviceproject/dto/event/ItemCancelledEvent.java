package com.example.paymentserviceproject.dto.event;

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
public record ItemCancelledEvent(
        @NotNull UUID bookingId,
        @NotNull UUID itemId,
        @NotNull UUID userId,
        // Nothing to refund when 0
        @NotNull @Positive Integer amount,
        @NotNull LocalDateTime startTime,
        @NotNull Instant cancelledAt,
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
