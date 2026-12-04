package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.Room;

import java.util.UUID;

public enum RoomData {
    ROOM1(UUID.randomUUID(), 201, true),
    ROOM2(UUID.randomUUID(), 202, true),
    ROOM3(UUID.randomUUID(), 203, true),
    ROOM4(UUID.randomUUID(), 204, true);

    private final UUID roomId;
    private final int roomNumber;
    private final boolean isActive;

    RoomData(
            UUID roomId,
            int roomNumber,
            boolean isActive
    ) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.isActive = isActive;
    }

    public Room get(UUID roomTypeId) {
        return new Room(roomId, roomTypeId, roomNumber, isActive);
    }
}