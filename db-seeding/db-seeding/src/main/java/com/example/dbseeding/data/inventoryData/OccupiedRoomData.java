package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.OccupiedRoom;
import com.example.dbseeding.models.inventoryModels.Room;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 *         UUID occupiedId,
 *         UUID roomId,
 *         Room room,
 *         LocalDateTime fromTime,
 *         LocalDateTime toTime,
 *         boolean booked
 */

public enum OccupiedRoomData {
    OCCUPIED1(UUID.randomUUID(), LocalDate.now().plusDays(5).atTime(15, 0), LocalDate.now().plusDays(12).atTime(12, 0), true), // ROOM2, BOOKING1
    OCCUPIED2(UUID.randomUUID(), LocalDate.now().plusDays(2).atTime(15, 0), LocalDate.now().plusDays(5).atTime(12, 0),  true), // ROOM2, BOOKING2
    OCCUPIED3(UUID.randomUUID(), LocalDate.now().plusDays(4).atTime(15, 0), LocalDate.now().plusDays(8).atTime(12, 0),  true), // ROOM3, BOOKING3
    OCCUPIED4(UUID.randomUUID(), LocalDate.now().plusDays(5).atTime(15, 0), LocalDate.now().plusDays(7).atTime(12, 0),  true), // ROOM4, BOOKING4
    OCCUPIED5(UUID.randomUUID(), LocalDate.now().plusDays(7).atTime(15, 0), LocalDate.now().plusDays(14).atTime(12, 0), true), // ROOM4, BOOKING5
    OCCUPIED6(UUID.randomUUID(), LocalDate.now().plusDays(1).atTime(15, 0), LocalDate.now().plusDays(15).atTime(12, 0), true), // ROOM1, BOOKING6
    OCCUPIED7(UUID.randomUUID(), LocalDate.now().plusDays(9).atTime(15, 0), LocalDate.now().plusDays(13).atTime(12, 0), true); // ROOM3, BOOKING7

    private final UUID occupiedId;
    private final LocalDateTime fromTime, toTime;
    private final boolean booked;

    OccupiedRoomData(UUID occupiedId, LocalDateTime fromTime, LocalDateTime toTime, boolean booked) {
        this.occupiedId = occupiedId;
        this.fromTime = fromTime;
        this.toTime = toTime;
        this.booked = booked;
    }

    public OccupiedRoom get(Room room) {
        return new OccupiedRoom(occupiedId, room.roomId(), room, fromTime, toTime, booked);
    }
}
