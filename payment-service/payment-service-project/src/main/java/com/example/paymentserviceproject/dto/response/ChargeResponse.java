package com.example.paymentserviceproject.dto.response;

import java.util.UUID;

/**
 * A booking's payment, as the caller sees it.
 *
 * @param paymentId the payment's id
 * @param amount    what was actually paid, in whole units of the currency
 * @param currency  the currency paid in
 */
public record ChargeResponse(
        UUID paymentId,
        int amount,
        String currency
) {}
