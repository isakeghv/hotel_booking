-- One row per refunded room (payment-item-cancelled), with its extras. A row only exists when money was refunded.
-- A room is refunded at most once, so its item_id is the primary key: a second refund is refused.
CREATE TABLE item_refunds(
    item_id UUID PRIMARY KEY,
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

-- Finding a payment's room refunds, to work out what is left of it to refund
CREATE INDEX idx_item_refunds_payment ON item_refunds(payment_id);
