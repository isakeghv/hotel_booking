package com.example.notificationserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One email sent, or attempted, to a user, with all of its text, so the exact content can be shown later.
 */
@Entity
@Table(name = "emails")
public class Email {

    private static final int MAX_FAILURE_REASON_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "email_id")
    private UUID emailId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private EmailType type;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "booking_id")
    private UUID bookingId;

    @Column(name = "recipient_email")
    private String recipientEmail;

    @Column(name = "recipient_first_name", length = 100)
    private String recipientFirstName;

    @Column(name = "recipient_last_name", length = 100)
    private String recipientLastName;

    @Column(name = "subject")
    private String subject;

    @Column(name = "body", columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EmailStatus status;

    @Column(name = "provider_message_id")
    private String providerMessageId;

    @Column(name = "failure_reason", length = MAX_FAILURE_REASON_LENGTH)
    private String failureReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    /**
     * Required by JPA.
     */
    protected Email() {
    }

    /**
     * Starts a new email that has no recipient, content or outcome yet.
     *
     * @param type      the kind of email
     * @param userId    the user the email is for
     * @param bookingId the booking the email is about, or {@code null} if it is not about a booking
     * @param createdAt when the email was built or attempted
     */
    public Email(EmailType type, UUID userId, UUID bookingId, Instant createdAt) {
        this.type = type;
        this.userId = userId;
        this.bookingId = bookingId;
        this.createdAt = createdAt;
    }

    /**
     * Sets the recipient, as fetched from the user-service.
     *
     * @param email     the recipient's email address
     * @param firstName the recipient's first name
     * @param lastName  the recipient's last name
     */
    public void setRecipient(String email, String firstName, String lastName) {
        this.recipientEmail = email;
        this.recipientFirstName = firstName;
        this.recipientLastName = lastName;
    }

    /**
     * Sets the text that is sent.
     *
     * @param subject the subject line
     * @param body    the full body text
     */
    public void setContent(String subject, String body) {
        this.subject = subject;
        this.body = body;
    }

    /**
     * Records that the email provider accepted the email.
     *
     * @param providerMessageId the provider's id for the email
     * @param sentAt            when the provider accepted it
     */
    public void markAccepted(String providerMessageId, Instant sentAt) {
        this.status = EmailStatus.ACCEPTED;
        this.providerMessageId = providerMessageId;
        this.sentAt = sentAt;
    }

    /**
     * Records that the email could not be sent. The reason is cut to fit its column.
     *
     * @param failureReason why the email could not be sent
     */
    public void markFailed(String failureReason) {
        this.status = EmailStatus.FAILED;
        this.failureReason = truncateFailureReason(failureReason);
    }

    /**
     * Cuts a failure reason to the length of its column.
     *
     * @param reason the full reason, may be {@code null}
     * @return the reason, at most {@value #MAX_FAILURE_REASON_LENGTH} characters long
     */
    private static String truncateFailureReason(String reason) {
        if (reason == null || reason.length() <= MAX_FAILURE_REASON_LENGTH) {
            return reason;
        }
        return reason.substring(0, MAX_FAILURE_REASON_LENGTH);
    }
}
