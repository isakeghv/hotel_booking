-- One row per refund that moved money: a cancellation that gets nothing back gets no row.
-- What the refund was for is shown by which kind table has a row for it: booking_refund, item_refund or
-- addon_refund. Each refund has exactly one of them (written together by the service; not enforced by the schema).
-- A booking, room or extra can be refunded more than once over time (once per payment), so the kind ids are not
-- unique: a repeat is stopped by the per-booking lock and the service's "already refunded for this payment?" check.
CREATE TABLE refunds(
    refund_id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payments(payment_id),
    -- Whole units of the payment's currency, never more than is left of the payment
    amount INT NOT NULL,
    -- When it was cancelled (the time the 48 h rule was applied to), or when the booking's save failed
    cancelled_at TIMESTAMPTZ NOT NULL,
    -- Whether the 48 h rule was ignored: staff asked, or the booking could not be saved
    ignore_refund_deadline BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (amount > 0)
);

-- A payment's refunds: summing what is left of it, and "already refunded for this payment?"
CREATE INDEX idx_refunds_payment ON refunds(payment_id);

-- A whole booking was refunded. booking_id is not unique: once per payment
CREATE TABLE booking_refund(
    refund_id UUID PRIMARY KEY REFERENCES refunds(refund_id),
    booking_id UUID NOT NULL
);

-- One room (with its extras) was refunded. item_id is not unique: once per payment
CREATE TABLE item_refund(
    refund_id UUID PRIMARY KEY REFERENCES refunds(refund_id),
    item_id UUID NOT NULL
);

-- One extra was refunded. addon_id is not unique: once per payment
CREATE TABLE addon_refund(
    refund_id UUID PRIMARY KEY REFERENCES refunds(refund_id),
    addon_id UUID NOT NULL
);
