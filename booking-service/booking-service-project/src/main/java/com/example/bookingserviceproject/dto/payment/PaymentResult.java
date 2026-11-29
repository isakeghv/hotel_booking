package com.example.bookingserviceproject.dto.payment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/**
 * A successful payment. Only the fields the booking-service uses are read.
 *
 * @param paymentId the payment-service's id of the payment
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentResult(UUID paymentId) {

    /**
     * The body of the payment-service's response: {@code {"payment": {...}}}.
     *
     * @param payment the successful payment
     */
    public record Result(PaymentResult payment) {}
}
