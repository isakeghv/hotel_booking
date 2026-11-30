package com.example.paymentserviceproject.exception;

/**
 * Thrown by the refund services when another payment operation holds the
 * booking's lock. Kafka retries the event.
 */
public class BookingLockedException extends RuntimeException{
    // Only reaches the logs
    private static final String BOOKING_LOCKED_MESSAGE = "Another payment operation is running for this booking";

    /**
     * Creates the exception with its message for the logs.
     */
    public BookingLockedException() {super(BOOKING_LOCKED_MESSAGE); }
}
