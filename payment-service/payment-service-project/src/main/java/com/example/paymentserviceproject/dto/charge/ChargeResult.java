package com.example.paymentserviceproject.dto.charge;

import com.example.paymentserviceproject.dto.response.Envelopes;

/**
 * The result of a charge: the body to answer with, and whether the booking was charged now or earlier.
 *
 * @param paymentResult the success body, {@code {"payment": {...}}}
 * @param isNewCharge   true if the booking was charged now, false if it was paid earlier
 */
public record ChargeResult(Envelopes.PaymentResult paymentResult, boolean isNewCharge) {

    /**
     * @param paymentResult the body of the payment just charged
     * @return the result of a new charge
     */
    public static ChargeResult forNewCharge(Envelopes.PaymentResult paymentResult){
        return new ChargeResult(paymentResult, true);
    }

    /**
     * @param paymentResult the body of the booking's earlier payment
     * @return the result of a repeat, where nothing was charged
     */
    public static ChargeResult forEarlierCharge(Envelopes.PaymentResult paymentResult){
        return new ChargeResult(paymentResult, false);
    }
}
