package com.example.notificationserviceproject.exception;

/**
 * A user's contact info could not be fetched: the user doesn't exist, the user-service answered with an error
 * or an empty body, timed out or could not be reached.
 */
public class UserContactUnavailableException extends RuntimeException {

    /**
     * Creates the exception for a response that held no contact info.
     *
     * @param message why the contact info is unavailable
     */
    public UserContactUnavailableException(String message) {
        super(message);
    }

    /**
     * Creates the exception for a failed call to the user-service.
     *
     * @param message why the contact info is unavailable
     * @param cause   the error from the call
     */
    public UserContactUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
