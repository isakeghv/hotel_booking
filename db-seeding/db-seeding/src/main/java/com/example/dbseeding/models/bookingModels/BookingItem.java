package com.example.dbseeding.models.bookingModels;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingItem(
        UUID itemId,
        Booking booking,
        int roomNumber,
        UUID roomTypeId,
        String roomTypeName,
        UUID variantId,
        String variantName,
        LocalDateTime fromTime,
        LocalDateTime toTime,
        int price,
        boolean checkedIn,
        boolean checkedOut
) { }
