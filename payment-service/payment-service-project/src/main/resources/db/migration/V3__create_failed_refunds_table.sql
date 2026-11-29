-- One row per refund event that failed its last retry and was moved to its dead-letter topic,
-- kept for a later fallback. An event that cannot be read is not stored here.
-- A row cannot be written while the database is down (see edgecase-notes.md, 9).
CREATE TABLE failed_refunds(
    failed_refund_id UUID PRIMARY KEY,
    booking_id UUID NOT NULL,
    payment_id UUID NOT NULL REFERENCES payments(payment_id),
    refund_type VARCHAR(20) NOT NULL,
    -- The refund that was asked for: the event's amount
    amount INT NOT NULL,
    -- From the event, so the refund can be decided again later
    cancelled_at TIMESTAMPTZ NOT NULL,
    ignore_refund_deadline BOOLEAN NOT NULL,
    failed_at TIMESTAMPTZ NOT NULL,
    CHECK (refund_type IN ('BOOKING', 'ITEM', 'ADDON'))
);
