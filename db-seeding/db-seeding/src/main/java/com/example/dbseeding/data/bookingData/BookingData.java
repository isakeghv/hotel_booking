package com.example.dbseeding.data.bookingData;

import com.example.dbseeding.models.bookingModels.Booking;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 *         UUID bookingId,
 *         UUID userId,
 *         LocalDateTime startTime,
 *         LocalDateTime endTime,
 *         int totalPrice,
 *         String currency,
 *         Instant createdAt
 */
public enum BookingData {
    BOOKING1(LocalDate.now().plusDays(5).atTime(15, 0), LocalDate.now().plusDays(12).atTime(12, 0), "USD", Instant.now()),
    BOOKING2(LocalDate.now().plusDays(2).atTime(15, 0), LocalDate.now().plusDays(5).atTime(12, 0), "USD", Instant.now()),
    BOOKING3(LocalDate.now().plusDays(4).atTime(15, 0), LocalDate.now().plusDays(8).atTime(12, 0), "USD", Instant.now()),
    BOOKING4(LocalDate.now().plusDays(5).atTime(15, 0), LocalDate.now().plusDays(7).atTime(12, 0), "USD", Instant.now()),
    BOOKING5(LocalDate.now().plusDays(7).atTime(15, 0), LocalDate.now().plusDays(14).atTime(12, 0), "USD", Instant.now()),
    BOOKING6(LocalDate.now().plusDays(1).atTime(15, 0), LocalDate.now().plusDays(15).atTime(12, 0), "USD", Instant.now()),
    BOOKING7(LocalDate.now().plusDays(9).atTime(15, 0), LocalDate.now().plusDays(13).atTime(12, 0), "USD", Instant.now());

    private final LocalDateTime startTime, endTime;
    private final String currency;
    private final Instant createdAt;

    BookingData(
            LocalDateTime startTime,
            LocalDateTime endTime,
            String currency,
            Instant createdAt
    ){
        this.startTime = startTime;
        this.endTime = endTime;
        this.currency = currency;
        this.createdAt = createdAt;
    }

    public Booking with(UUID userId, int totalPrice){
        return new Booking(UUID.randomUUID(), userId, startTime, endTime, totalPrice, currency, createdAt);
    }
}
