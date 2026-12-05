package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.dto.response.RoomOverviewResponse;
import com.example.inventoryserviceproject.model.Room;
import com.example.inventoryserviceproject.model.RoomType;
import org.springframework.stereotype.Component;

/**
 * Converts room entities into {@link RoomOverviewResponse} response objects.
 */
@Component
public class RoomOverviewResMapper {

    /**
     * Builds the overview of a single room. The room must be loaded with its
     * room type, e.g. through an {@code @EntityGraph}, otherwise each access to
     * it runs an extra query.
     *
     * @param room the room, with its room type loaded
     * @return the response object
     */
    public RoomOverviewResponse toResponse(Room room){
        RoomType roomType = room.getRoomType();
        RoomOverviewResponse.RoomTypeInfo roomTypeInfo = new RoomOverviewResponse.RoomTypeInfo(roomType.getRoomTypeId(), roomType.getName());

        return new RoomOverviewResponse(
                room.getRoomId(),
                room.getRoomNumber(),
                room.getIsActive(),
                roomTypeInfo);
    }
}
