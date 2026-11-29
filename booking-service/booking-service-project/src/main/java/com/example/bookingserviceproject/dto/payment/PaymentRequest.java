package com.example.bookingserviceproject.dto.payment;

import com.example.bookingserviceproject.dto.request.CardDetails;

import java.util.UUID;

/**
 * The body of {@code POST /payments} on the payment-service. Contains card
 * data: never log it. {@link CardDetails#toString()} hides it.
 *
 * @param bookingId the cart's bookingId, the payment's key
 * @param userId    the id of the user who pays
 * @param amount    the cart's total, in whole units of the currency
 * @param currency  the currency
 * @param card      the card to pay with
 */
public record PaymentRequest(UUID bookingId, UUID userId, int amount, String currency, CardDetails card) {}
