package com.example.paymentserviceproject.utils;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Whether a cancellation is refunded: the 48 h rule, the same for everyone,
 * whoever cancelled. It is applied at the time of the cancellation, never at
 * the time the event is read, so a slow delivery never costs a refund. A booking
 * that could not be saved after its payment is always refunded in full: see
 * {@link #IS_DEADLINE_IGNORED_FOR_UNSAVED_BOOKING}.
 */
public final class RefundRules {

    /**
     * A booking that could not be saved after its payment is refunded in full,
     * whatever the time: the 48 h rule does not apply to it. Stored as its
     * refund's {@code ignore_refund_deadline}.
     */
    public static final boolean IS_DEADLINE_IGNORED_FOR_UNSAVED_BOOKING = true;

    // Must match the booking-service's rule, which uses it to show staff what a booking is still worth
    private static final Duration REFUND_DEADLINE = Duration.ofHours(48);

    private RefundRules(){}

    /**
     * Decides whether a cancellation is refunded. It is when it was cancelled at
     * or before the deadline (48 h before the start; exactly 48 h is still in
     * time), or when staff asked to ignore the deadline and the booking had not
     * started yet.
     *
     * @param startTime            when the booking starts (local hotel time)
     * @param cancelledAt          when it was cancelled (UTC)
     * @param ignoreRefundDeadline true if staff asked to refund regardless of the deadline
     * @param serverZone           the time zone the start time is in: the server's
     * @return true if the cancellation is refunded
     */
    public static boolean isRefundable(LocalDateTime startTime, Instant cancelledAt,
                                       boolean ignoreRefundDeadline, ZoneId serverZone){
        LocalDateTime cancelledAtLocal = LocalDateTime.ofInstant(cancelledAt, serverZone);
        boolean isAtOrBeforeDeadline = isAtOrBeforeDeadline(cancelledAtLocal, startTime);
        boolean isStaffOverride = ignoreRefundDeadline && hadNotStarted(cancelledAtLocal, startTime);
        return isAtOrBeforeDeadline || isStaffOverride;
    }

    private static boolean isAtOrBeforeDeadline(LocalDateTime cancelledAtLocal, LocalDateTime startTime){
        LocalDateTime refundDeadline = startTime.minus(REFUND_DEADLINE);
        return !cancelledAtLocal.isAfter(refundDeadline);
    }

    private static boolean hadNotStarted(LocalDateTime cancelledAtLocal, LocalDateTime startTime){
        return cancelledAtLocal.isBefore(startTime);
    }
}
