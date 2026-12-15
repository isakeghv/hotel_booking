package com.example.dbseeding.models.inventoryModels;

import com.example.dbseeding.data.inventoryData.*;

import java.util.List;
import java.util.Map;

public record InventoryContent(
        Map<RoomTypeData, RoomType> roomTypes,
        Map<RoomTypeVariantData, RoomTypeVariant> variants,
        Map<RoomData, Room> rooms,
        Map<BedData, Bed> beds,
        Map<ExtraCategoryData, ExtraCategory> extraCategories,
        Map<ExtraData, Extra> extras,
        Map<OccupiedRoomData, OccupiedRoom> occupiedRooms,
        List<RoomBed> roomBeds,
        List<RoomIncludes> roomIncludes,
        List<VariantIncludes> variantIncludes,
        List<ImageData> images
) {}
