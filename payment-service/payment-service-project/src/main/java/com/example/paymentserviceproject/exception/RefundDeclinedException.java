package com.example.paymentserviceproject.exception;

/**
 * Thrown when the payment provider declines a refund. It makes Kafka retry the
 * event; after the last try it goes to its dead-letter topic and is recorded as
 * a failed refund.
 */
public class RefundDeclinedException extends RuntimeException{
    /**
     * Creates the exception with a message for the logs.
     *
     * @param message what was declined
     */
    public RefundDeclinedException(String message) {super(message); }
}
