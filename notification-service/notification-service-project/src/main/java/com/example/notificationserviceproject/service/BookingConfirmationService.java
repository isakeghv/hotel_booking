package com.example.notificationserviceproject.service;

import com.example.notificationserviceproject.client.EmailSender;
import com.example.notificationserviceproject.client.UserClient;
import com.example.notificationserviceproject.dto.email.EmailMessage;
import com.example.notificationserviceproject.dto.email.SendResult;
import com.example.notificationserviceproject.dto.event.BookingConfirmedEvent;
import com.example.notificationserviceproject.dto.user.UserContactInfo;
import com.example.notificationserviceproject.exception.EmailSendException;
import com.example.notificationserviceproject.exception.UserContactUnavailableException;
import com.example.notificationserviceproject.mapper.BookingConfirmedEmailMapper;
import com.example.notificationserviceproject.model.Email;
import com.example.notificationserviceproject.model.EmailStatus;
import com.example.notificationserviceproject.model.EmailType;
import com.example.notificationserviceproject.repository.EmailRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Sends the booking confirmation email and stores what was sent, or why it could not be sent.
 */
@Service
public class BookingConfirmationService {

    private static final Logger log = LoggerFactory.getLogger(BookingConfirmationService.class);

    private final UserClient userClient;
    private final EmailSender emailSender;
    private final BookingConfirmedEmailMapper emailMapper;
    private final EmailRepository emailRepository;

    /**
     * Creates the service.
     *
     * @param userClient      fetches the guest's contact info
     * @param emailSender     hands the email to the email provider
     * @param emailMapper     builds the email text
     * @param emailRepository stores the email
     */
    public BookingConfirmationService(UserClient userClient,
                                      EmailSender emailSender,
                                      BookingConfirmedEmailMapper emailMapper,
                                      EmailRepository emailRepository) {
        this.userClient = userClient;
        this.emailSender = emailSender;
        this.emailMapper = emailMapper;
        this.emailRepository = emailRepository;
    }

    /**
     * Sends the confirmation email for a booking and stores one email row with the outcome.
     * <p>
     * A redelivered event is skipped when the email was already accepted for the booking; after a failed attempt
     * it is sent again. Failures to fetch the contact info or send the email are stored as {@code FAILED} rows and
     * logged. Any other exception propagates, so Kafka redelivers the event.
     * <p>
     * The row is saved once, after the outcome is known, so only the outcome is ever written.
     *
     * @param event the confirmed booking
     */
    @Transactional
    public void sendConfirmation(BookingConfirmedEvent event) {
        UUID bookingId = event.bookingId();
        boolean alreadyAccepted = emailRepository.existsByBookingIdAndTypeAndStatus(
                bookingId, EmailType.BOOKING_CONFIRMED, EmailStatus.ACCEPTED);
        if (alreadyAccepted) {
            return;
        }

        UUID userId = event.userId();
        Instant createdAt = Instant.now();
        Email email = new Email(EmailType.BOOKING_CONFIRMED, userId, bookingId, createdAt);

        attemptDelivery(email, event);
        emailRepository.save(email);
    }

    /**
     * Fetches the guest's contact info, builds the email and sends it, recording the outcome on the email row.
     *
     * @param email the row to record the recipient, content and outcome on
     * @param event the confirmed booking
     */
    private void attemptDelivery(Email email, BookingConfirmedEvent event) {
        UUID bookingId = event.bookingId();
        UUID userId = event.userId();

        UserContactInfo recipient;
        try {
            recipient = userClient.getContactInfo(userId);
        } catch (UserContactUnavailableException e) {
            // TODO: retry when the user-service is temporarily unavailable
            recordFailure(email, bookingId, e);
            return;
        }

        EmailMessage message = emailMapper.toEmailMessage(event, recipient);
        String recipientEmail = recipient.email();
        String firstName = recipient.firstName();
        String lastName = recipient.lastName();
        String subject = message.subject();
        String body = message.body();
        email.setRecipient(recipientEmail, firstName, lastName);
        email.setContent(subject, body);

        send(email, bookingId, message);
    }

    /**
     * Hands the email to the email provider and records whether it was accepted. A returned result always means
     * the provider accepted the email; failures come back as {@link EmailSendException}.
     *
     * @param email     the row to record the outcome on
     * @param bookingId the booking, for the error log
     * @param message   the email to send
     */
    private void send(Email email, UUID bookingId, EmailMessage message) {
        try {
            SendResult result = emailSender.send(message);
            String providerMessageId = result.providerMessageId();
            Instant sentAt = Instant.now();
            email.markAccepted(providerMessageId, sentAt);
        } catch (EmailSendException e) {
            // TODO: retry EmailTemporaryFailureException
            recordFailure(email, bookingId, e);
        }
    }

    /**
     * Marks the email as failed with the exception's message as the reason, and logs the error.
     *
     * @param email     the row to mark
     * @param bookingId the booking, for the error log
     * @param exception why the email could not be sent
     */
    private void recordFailure(Email email, UUID bookingId, RuntimeException exception) {
        String reason = exception.getMessage();
        email.markFailed(reason);
        log.error("Booking confirmation email for booking {} failed", bookingId, exception);
    }
}
