package com.example.paymentserviceproject.mapper;

import com.example.paymentserviceproject.dto.response.ChargeResponse;
import com.example.paymentserviceproject.dto.response.Envelopes;
import com.example.paymentserviceproject.model.Payment;

/**
 * Turns payments into the bodies returned to the caller.
 */
public final class PaymentMapper {

    private PaymentMapper(){}

    /**
     * @param payment the payment
     * @return the success body, {@code {"payment": {...}}}
     */
    public static Envelopes.PaymentResult toPaymentResult(Payment payment){
        ChargeResponse chargeResponse = toChargeResponse(payment);
        return new Envelopes.PaymentResult(chargeResponse);
    }

    private static ChargeResponse toChargeResponse(Payment payment){
        return new ChargeResponse(payment.getPaymentId(), payment.getAmount(), payment.getCurrency());
    }
}
