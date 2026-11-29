package com.example.paymentserviceproject.exception;

/**
 * Thrown when a Kafka event cannot be read, or has a missing or invalid field.
 * It is never retried: it would fail the same way. The event goes to its
 * dead-letter topic at once.
 */
public class InvalidEventException extends RuntimeException{
    /**
     * Creates the exception for an event whose fields failed a check.
     *
     * @param message what is wrong with the event
     */
    public InvalidEventException(String message) {super(message); }

    /**
     * Creates the exception for an event that could not be read.
     *
     * @param message what is wrong with the event
     * @param cause   the reading error
     */
    public InvalidEventException(String message, Throwable cause) {super(message, cause); }
}
