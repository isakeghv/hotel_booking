package com.example.notificationserviceproject.exception;

/**
 * The email provider is down, timed out or rate-limited. A later attempt may succeed.
 */
public class EmailTemporaryFailureException extends EmailSendException {

    /**
     * Creates the exception.
     *
     * @param message why the email was not accepted
     * @param cause   the provider error behind it
     */
    public EmailTemporaryFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}
