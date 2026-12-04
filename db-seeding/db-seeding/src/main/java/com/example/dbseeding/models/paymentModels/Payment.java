package com.example.dbseeding.models.paymentModels;

import java.time.Instant;
import java.util.UUID;

public record Payment(
        UUID paymentId,
        UUID bookingId,
        UUID userId,
        int amount,
        String currency,
        String cardLastFourDigits,
        Instant createdAt
) {
}
