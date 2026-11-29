-- One row per refunded booking (payment-booking-cancelled). A row only exists when money was refunded:
-- a cancellation that gets nothing back gets no row.
-- A booking is refunded at most once, so its booking_id is the primary key: a second refund is refused.
CREATE TABLE booking_refunds(
    booking_id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payments(payment_id),
    -- Whole units of the payment's currency, never more than the payment charged
    amount INT NOT NULL,
    -- The event's cancelledAt: the time the 48 h rule was applied to
    cancelled_at TIMESTAMPTZ NOT NULL,
    -- Whether staff asked to ignore the 48 h rule
    ignore_refund_deadline BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (amount > 0)
);
