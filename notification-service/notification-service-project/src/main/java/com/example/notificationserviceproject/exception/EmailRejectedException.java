package com.example.notificationserviceproject.exception;

/**
 * The email provider refused the email, e.g. because of an invalid address. Retrying will not help.
 */
public class EmailRejectedException extends EmailSendException {

    /**
     * Creates the exception.
     *
     * @param message why the email was refused
     * @param cause   the provider error behind it
     */
    public EmailRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
