package com.example.dbseeding.data.paymentData;

import com.example.dbseeding.models.paymentModels.Payment;

import java.time.Instant;
import java.util.UUID;

public enum PaymentData {
    PAYMENT1(UUID.randomUUID(), 1795, "USD", "4242", Instant.now()), // BOOKING1
    PAYMENT2(UUID.randomUUID(), 600,  "USD", "1881", Instant.now()), // BOOKING2
    PAYMENT3(UUID.randomUUID(), 900,  "USD", "0005", Instant.now()), // BOOKING3
    PAYMENT4(UUID.randomUUID(), 400,  "USD", "4444", Instant.now()), // BOOKING4
    PAYMENT5(UUID.randomUUID(), 1630, "USD", "1117", Instant.now()), // BOOKING5
    PAYMENT6(UUID.randomUUID(), 3150, "USD", "0004", Instant.now()), // BOOKING6
    PAYMENT7(UUID.randomUUID(), 1000, "USD", "5556", Instant.now()); // BOOKING7

    private final UUID paymentId;
    private final int amount;
    private final String currency, cardLastFourDigits;
    private final Instant createdAt;

    PaymentData(UUID paymentId, int amount, String currency, String cardLastFourDigits, Instant createdAt) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.cardLastFourDigits = cardLastFourDigits;
        this.createdAt = createdAt;
    }

    public Payment with(UUID bookingId, UUID userId) {
        return new Payment(paymentId, bookingId, userId, amount, currency, cardLastFourDigits, createdAt);
    }
}
