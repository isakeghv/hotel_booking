package com.example.inventoryserviceproject.repository;

import com.example.inventoryserviceproject.model.RoomIncludes;
import com.example.inventoryserviceproject.model.RoomIncludesId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link RoomIncludes} entities, which link extras to room
 * types.
 */
public interface RoomIncludesRepository  extends JpaRepository<RoomIncludes, RoomIncludesId> {

    /**
     * Finds the extras included with a room type.
     *
     * @param roomTypeId the id of the room type
     * @return the included extras, or an empty list if there are none
     */
    List<RoomIncludes> findAllByIdRoomTypeId(UUID roomTypeId);
}
