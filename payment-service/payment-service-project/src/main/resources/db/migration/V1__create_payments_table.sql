-- One row per successful charge: a payment exists only when its charge succeeded (a declined charge leaves no row,
-- and a charge in progress is shown by the booking's lock in Redis).
-- The booking_id is the booking-service's bookingId. It is only stored, there is no foreign key across services.
-- A booking can have several payments over time: a booking whose payment was refunded as a whole (e.g. its save
-- failed) can be charged again. The per-booking lock keeps it to one charge at a time.
-- Card data is never stored: only the last 4 digits.
CREATE TABLE payments(
    payment_id UUID PRIMARY KEY,
    booking_id UUID NOT NULL,
    user_id UUID NOT NULL,
    -- Whole units of the currency
    amount INT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    card_last4 VARCHAR(4) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (amount > 0)
);

-- Finding a booking's latest payment, e.g. "is this booking already paid?": filtered and sorted by the index
CREATE INDEX idx_payments_booking_created ON payments(booking_id, created_at DESC);
