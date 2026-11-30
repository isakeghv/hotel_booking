package com.example.paymentserviceproject.exception;

/**
 * Thrown when the payment provider declines a refund: not an expected outcome.
 * It makes Kafka retry the event; after the last try it goes to its dead-letter
 * topic and is recorded as a failed refund.
 */
public class RefundDeclinedException extends RuntimeException{
    // Only reaches the logs
    private static final String REFUND_DECLINED_MESSAGE = "The payment provider declined the refund";

    /**
     * Creates the exception with its message for the logs.
     */
    public RefundDeclinedException() {super(REFUND_DECLINED_MESSAGE); }
}
