package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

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
@Schema(description = "A room (room number) in the overview of all rooms")
public record RoomOverviewResponse(
        @Schema(description = "Id of the room")
        UUID roomId,
        @Schema(description = "The room number. The digits before the last two are the floor", example = "201")
        int roomNumber,
        @Schema(description = "Whether the room is active. Inactive rooms are never booked")
        boolean active,
        @Schema(description = "The room type the room belongs to")
        RoomTypeInfo roomType
) {
    /**
     * The room type a room belongs to.
     *
     * @param roomTypeId the id of the room type
     * @param name       the name of the room type
     */
    @Schema(description = "The room type a room belongs to")
    public record RoomTypeInfo(
            @Schema(description = "Id of the room type")
            UUID roomTypeId,
            @Schema(description = "Name of the room type", example = "Double room")
            String name
    ) {}
}
