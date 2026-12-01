package com.example.notificationserviceproject.exception;

/**
 * Base for every reason the email provider did not accept an email.
 */
public abstract class EmailSendException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message why the email was not accepted
     * @param cause   the provider error behind it
     */
    protected EmailSendException(String message, Throwable cause) {
        super(message, cause);
    }
}
