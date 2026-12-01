package com.example.notificationserviceproject.client;

import com.example.notificationserviceproject.dto.email.EmailMessage;
import com.example.notificationserviceproject.dto.email.SendResult;
import com.example.notificationserviceproject.exception.EmailRejectedException;
import com.example.notificationserviceproject.exception.EmailTemporaryFailureException;

/**
 * What any email provider (SendGrid, Amazon SES and the like) must do, so a real one can replace the simulated
 * one without changing the service.
 */
public interface EmailSender {

    /**
     * Hands an email to the email provider.
     *
     * @param message the email to send
     * @return the provider's acceptance and its id for the email
     * @throws EmailTemporaryFailureException the provider is down, timed out or rate-limited; a later attempt may succeed
     * @throws EmailRejectedException         the provider refused the email (e.g. invalid address); retrying will not help
     */
    SendResult send(EmailMessage message);
}
