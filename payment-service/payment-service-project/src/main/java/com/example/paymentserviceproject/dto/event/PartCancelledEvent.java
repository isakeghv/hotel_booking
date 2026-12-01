package com.example.paymentserviceproject.dto.event;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A cancelled part of a paid booking (a room or an extra), as the shared part
 * refund flow reads it. Implemented by the room and extra events, whose record
 * accessors match it; each adds {@link #partId()}.
 */
public interface PartCancelledEvent {

    /**
     * @return the booking the part belongs to
     */
    UUID bookingId();

    /**
     * @return the cancelled room's or extra's id
     */
    UUID partId();

    /**
     * @return what to refund at most, in whole units of the payment's currency
     */
    Integer amount();

    /**
     * @return when the booking starts (local hotel time), for the 48 h rule
     */
    LocalDateTime startTime();

    /**
     * @return when the part was cancelled (UTC); the 48 h rule is applied at this time
     */
    Instant cancelledAt();

    /**
     * @return true if staff asked to refund regardless of the 48 h rule
     */
    Boolean ignoreRefundDeadline();
}
