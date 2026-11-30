package com.example.paymentserviceproject.dto.refund;

/**
 * The amount of one refund: the only column read when summing what a payment
 * has refunded. A Spring Data projection: the component name must match the
 * refund entities' {@code amount}, and it must keep only its canonical constructor.
 *
 * @param amount what was refunded, in whole units of the payment's currency
 */
public record RefundedAmount(int amount) {}
