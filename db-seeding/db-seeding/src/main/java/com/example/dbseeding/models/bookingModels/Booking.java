package com.example.dbseeding.models.bookingModels;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record Booking(
        UUID bookingId,
        UUID userId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int totalPrice,
        String currency,
        Instant createdAt
) { }
