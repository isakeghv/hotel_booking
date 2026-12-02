package com.example.paymentserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * A booking's payment, as the caller sees it.
 *
 * @param paymentId the payment's id
 * @param amount    what was actually paid, in whole units of the currency
 * @param currency  the currency paid in
 */
public record ChargeResponse(
        @Schema(description = "The payment's id")
        UUID paymentId,

        @Schema(description = "What was actually paid, in whole units of the currency. Can be checked against the cart", example = "800")
        int amount,

        @Schema(description = "The currency paid in", example = "USD")
        String currency
) {}
