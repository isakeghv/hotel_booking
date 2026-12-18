package com.example.inventoryserviceproject.utils;

import com.example.inventoryserviceproject.model.Bed;
import com.example.inventoryserviceproject.model.RoomBed;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Capacity calculations for room types. The capacity is never stored, but
 * calculated from the beds linked to the room type.
 */
public final class CapacityUtils {

    private CapacityUtils(){}

    /**
     * Calculates how many guests one room sleeps: each linked bed's capacity
     * times the number of those beds. Use this rather than repeating the
     * formula, so callers never disagree on what fits. A bed that no longer
     * exists counts as 0.
     *
     * @param roomBeds the beds linked to the room type
     * @param bedsById the bed types, by id
     * @return the number of guests one room sleeps, 0 if it has no beds
     */
    public static int roomCapacity(List<RoomBed> roomBeds, Map<UUID, Bed> bedsById){
        return roomBeds.stream()
                .mapToInt(roomBed -> {
                    Bed bed = bedsById.get(roomBed.getBedId());
                    return bed == null ? 0 : bed.getCapacity() * roomBed.getAmount();
                })
                .sum();
    }
}
