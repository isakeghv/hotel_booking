-- One row per charge attempt, so every attempt is kept as history.
-- The booking_id is the booking-service's bookingId: the payment's key. It is only stored, there is no foreign key across services.
-- A row is saved as PENDING before the charge, then set to SUCCESS or FAILED.
-- Card data is never stored: only the last 4 digits.
CREATE TABLE payments(
    payment_id UUID PRIMARY KEY,
    booking_id UUID NOT NULL,
    user_id UUID NOT NULL,
    -- Whole USD
    amount INT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    card_last4 VARCHAR(4) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CHECK (amount > 0),
    CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED'))
);

-- A booking is paid once: at most one successful payment per booking, also after it was refunded.
-- Any number of pending and failed attempts are allowed.
CREATE UNIQUE INDEX uq_payments_booking_success ON payments(booking_id) WHERE status = 'SUCCESS';

-- Finding a booking's payments, e.g. "is this booking already paid?"
CREATE INDEX idx_payments_booking ON payments(booking_id);
