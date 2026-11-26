-- One row per booking cancelled as a whole: all at once, or by cancelling its last active room.
-- A booking is cancelled exactly when it has a row. Its rooms and extras count as cancelled with it, without rows of their own.
-- The payment-service is told the booking_id (not cancellation_id, which is only used inside the booking-service).
CREATE TABLE cancelled_bookings(
    cancellation_id UUID PRIMARY KEY,
    -- UNIQUE: the database refuses a second cancellation of the same booking. Also the index for loading it with the booking
    booking_id UUID NOT NULL UNIQUE REFERENCES bookings(booking_id),
    cancelled_at TIMESTAMPTZ NOT NULL,
    cancelled_by VARCHAR(20) NOT NULL,
    -- The staff member who cancelled. Null when the customer cancelled
    cancelled_by_staff_id UUID,
    -- True when staff cancelled with ignoreRefundDeadline=true. Always false for customers
    refund_deadline_ignored BOOLEAN NOT NULL DEFAULT false,
    CHECK (cancelled_by IN ('CUSTOMER', 'STAFF')),
    CHECK ((cancelled_by = 'STAFF') = (cancelled_by_staff_id IS NOT NULL))
);
