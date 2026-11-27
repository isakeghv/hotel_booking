package com.example.paymentserviceproject.model;

/**
 * The outcome of one charge attempt. Only {@link #SUCCESS} counts as paid.
 */
public enum PaymentStatus {
    /** Saved before the charge; the outcome is not recorded yet. */
    PENDING,
    /** Charged. Counts as paid: the booking can never be charged again. */
    SUCCESS,
    /** Declined. */
    FAILED
}
