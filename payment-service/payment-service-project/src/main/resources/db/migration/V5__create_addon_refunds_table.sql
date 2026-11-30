-- One row per refunded extra (payment-addon-cancelled). A row only exists when money was refunded.
-- An extra is refunded at most once, so its addon_id is the primary key: a second refund is refused.
CREATE TABLE addon_refunds(
    addon_id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payments(payment_id),
    -- Whole units of the payment's currency, never more than is left of the payment
    amount INT NOT NULL,
    -- The event's cancelledAt: the time the 48 h rule was applied to
    cancelled_at TIMESTAMPTZ NOT NULL,
    -- Whether staff asked to ignore the 48 h rule
    ignore_refund_deadline BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (amount > 0)
);

-- Finding a payment's extra refunds, to work out what is left of it to refund
CREATE INDEX idx_addon_refunds_payment ON addon_refunds(payment_id);
