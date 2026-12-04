package com.example.dbseeding.data.inventoryData;

import com.example.dbseeding.models.inventoryModels.RoomType;

import java.util.UUID;

public enum RoomTypeData {
    ROOMTYPE1 (UUID.randomUUID(), 200, "Single bed room", true),
    ROOMTYPE2 (UUID.randomUUID(), 200, "Double bed room", true),
    ROOMTYPE3 (UUID.randomUUID(), 200, "Single bed room", true),
    ROOMTYPE4(UUID.randomUUID(), 200, "Single bed room", true);

    private final UUID roomTypeId;
    private final int price;
    private final String name;
    private final boolean isActive;

    RoomTypeData(
            UUID roomTypeId,
            int price,
            String name,
            boolean isActive
    ){
        this.roomTypeId = roomTypeId;
        this.price = price;
        this.name = name;
        this.isActive = isActive;
    }

    public RoomType get(){
        return new RoomType(roomTypeId, price, name, isActive);
    }
}
