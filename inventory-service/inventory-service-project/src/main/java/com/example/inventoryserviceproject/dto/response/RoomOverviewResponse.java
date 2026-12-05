package com.example.inventoryserviceproject.dto.response;

import java.util.UUID;

/**
 * A single room (room number) in the overview of all rooms, with the room
 * type it belongs to.
 *
 * @param roomId     the id of the room
 * @param roomNumber the room number
 * @param active     whether the room is active
 * @param roomType   the room type the room belongs to
 */
public record RoomOverviewResponse(
        UUID roomId,
        int roomNumber,
        boolean active,
        RoomTypeInfo roomType
) {
    /**
     * The room type a room belongs to.
     *
     * @param roomTypeId the id of the room type
     * @param name       the name of the room type
     */
    public record RoomTypeInfo(UUID roomTypeId, String name) {}
}
