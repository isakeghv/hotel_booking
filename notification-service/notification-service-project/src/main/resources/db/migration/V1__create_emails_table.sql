CREATE TABLE emails
(
    email_id             UUID PRIMARY KEY,
    type                 VARCHAR(50)  NOT NULL,
    user_id              UUID         NOT NULL,
    booking_id           UUID,
    recipient_email      VARCHAR(255),
    recipient_first_name VARCHAR(100),
    recipient_last_name  VARCHAR(100),
    subject              VARCHAR(255),
    body                 TEXT,
    status               VARCHAR(20)  NOT NULL,
    provider_message_id  VARCHAR(255),
    failure_reason       VARCHAR(500),
    created_at           TIMESTAMPTZ  NOT NULL,
    sent_at              TIMESTAMPTZ
);

CREATE INDEX idx_emails_booking_id ON emails (booking_id);
CREATE INDEX idx_emails_user_id_created_at ON emails (user_id, created_at);
