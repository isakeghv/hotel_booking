package com.example.paymentserviceproject.dto.response;

/**
 * The success bodies of the endpoints. Every body is an object with one key,
 * e.g. {@code {"payment": {...}}}. Each record here is one such body, so the
 * key and the content are typed.
 */
public final class Envelopes {

    private Envelopes(){}

    /** Body when a booking is paid: a new charge (201) or the earlier payment (200). */
    public record PaymentResult(ChargeResponse payment) {}
}
