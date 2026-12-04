package com.example.dbseeding.models.notificationModels;

import java.time.Instant;
import java.util.UUID;

public record NotificationEntry(
        UUID emailId,

        //Should be "BOOKING_CONFIRMED"
        String type,
        UUID userId,
        UUID bookingId,
        String recipientEmail,
        String recipientFirstName,
        String recipientLastName,
        String subject,
        String body,

        //Should be "ACCEPTED" or "FAILED"
        String status,
        String providerMessageId,
        String failureReason,
        Instant createdAt,
        Instant sentAt
) {
}
