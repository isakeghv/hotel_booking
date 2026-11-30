-- One row per refund event that failed its last retry and was moved to its dead-letter topic,
-- kept for a later fallback. An event that cannot be read is not stored here.
-- A row cannot be written while the database is down (see edgecase-notes.md, 9).
-- What the refund was for is shown by which kind table has a row for it: failed_booking_refund,
-- failed_item_refund or failed_addon_refund. Each failed refund has exactly one of them
-- (written together by the service; not enforced by the schema).
CREATE TABLE failed_refunds(
    failed_refund_id UUID PRIMARY KEY,
    payment_id UUID NOT NULL REFERENCES payments(payment_id),
    -- The refund that was asked for: the event's amount
    amount INT NOT NULL,
    -- From the event, so the refund can be decided again later
    cancelled_at TIMESTAMPTZ NOT NULL,
    ignore_refund_deadline BOOLEAN NOT NULL,
    failed_at TIMESTAMPTZ NOT NULL
);

-- A whole booking's refund failed. booking_id is not unique: a booking can fail more than once
CREATE TABLE failed_booking_refund(
    failed_refund_id UUID PRIMARY KEY REFERENCES failed_refunds(failed_refund_id),
    booking_id UUID NOT NULL
);

-- One room's refund failed. item_id is not unique: a room can fail more than once
CREATE TABLE failed_item_refund(
    failed_refund_id UUID PRIMARY KEY REFERENCES failed_refunds(failed_refund_id),
    item_id UUID NOT NULL
);

-- One extra's refund failed. addon_id is not unique: an extra can fail more than once
CREATE TABLE failed_addon_refund(
    failed_refund_id UUID PRIMARY KEY REFERENCES failed_refunds(failed_refund_id),
    addon_id UUID NOT NULL
);
