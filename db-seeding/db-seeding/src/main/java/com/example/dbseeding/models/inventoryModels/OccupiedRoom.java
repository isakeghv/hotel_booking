package com.example.dbseeding.models.inventoryModels;

import java.time.LocalDateTime;
import java.util.UUID;

public record OccupiedRoom(
        UUID occupiedId,
        UUID roomId,
        Room room,
        LocalDateTime fromTime,
        LocalDateTime toTime,
        boolean booked
) {
}
