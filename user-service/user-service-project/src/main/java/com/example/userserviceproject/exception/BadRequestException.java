package com.example.userserviceproject.exception;

/**
 * Thrown when the request is invalid in a way Bean Validation cannot check. Results in a 400 response.
 */
public class BadRequestException extends RuntimeException{
    /**
     * Creates the exception with a message that is returned to the client.
     *
     * @param message the error message
     */
    public BadRequestException(String message) {super(message); }
}
