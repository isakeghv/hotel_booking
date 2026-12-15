package com.example.dbseeding.service;

import com.example.dbseeding.data.authData.CredentialsData;
import com.example.dbseeding.data.inventoryData.*;
import com.example.dbseeding.data.userData.UserData;
import com.example.dbseeding.models.authModels.UserCredentials;
import com.example.dbseeding.models.inventoryModels.*;
import com.example.dbseeding.models.inventoryModels.ImageData;
import com.example.dbseeding.models.userModels.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class InventoryService {
    private static final String INSERT_ROOM_TYPE = "INSERT INTO room_type (type_id, room_price, name, is_active) VALUES (?, ?, ?, ?)";
    private static final String INSERT_EXTRA_CATEGORY = "INSERT INTO extra_categories (category_id, category) VALUES (?, ?)";
    private static final String INSERT_EXTRA = "INSERT INTO extras (extra_id, name, price, addon_possible, is_active, is_price_fixed, category_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String INSERT_BED = "INSERT INTO bed_types (bed_id, width, height, capacity, name) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_VARIANT = "INSERT INTO room_type_variants (variant_id, type_id, variant_name, extra_price, is_active, is_price_fixed) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String INSERT_ROOM = "INSERT INTO room_numbers (room_id, type_id, room_number, is_active) VALUES (?, ?, ?, ?)";
    private static final String INSERT_OCCUPIED = "INSERT INTO occupied_room (occupied_id, room_id, from_time, to_time, booked) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_ROOM_INCLUDES = "INSERT INTO room_includes (type_id, extra_id, amount, show_amount) VALUES (?, ?, ?, ?)";
    private static final String INSERT_VARIANT_INCLUDES = "INSERT INTO variants_include (variant_id, extra_id, amount, show_amount) VALUES (?, ?, ?, ?)";
    private static final String INSERT_ROOM_BED = "INSERT INTO room_beds (type_id, bed_id, amount) VALUES (?, ?, ?)";
    private static final String INSERT_IMAGE = "INSERT INTO room_images (image_id, type_id, file_name, image_text, alt_text, is_primary) VALUES (?, ?, ?, ?, ?, ?)";

    private final JdbcTemplate inventoryJdbc;

    public InventoryService(@Qualifier("inventoryJdbcTemplate") JdbcTemplate inventoryJdbc){
        this.inventoryJdbc = inventoryJdbc;
    }

    private void insertInDb(InventoryContent inventory){
        List<Object[]> roomTypes = new ArrayList<>();
        for (RoomType t : inventory.roomTypes().values()){
            roomTypes.add(new Object[]{t.roomTypeId(), t.roomPrice(), t.name(), t.isActive()});
        }
        inventoryJdbc.batchUpdate(INSERT_ROOM_TYPE, roomTypes);

        // Categories before extras: every extra references its category
        List<Object[]> extraCategories = new ArrayList<>();
        for (ExtraCategory c : inventory.extraCategories().values()){
            extraCategories.add(new Object[]{c.categoryId(), c.category()});
        }
        inventoryJdbc.batchUpdate(INSERT_EXTRA_CATEGORY, extraCategories);

        List<Object[]> extras = new ArrayList<>();
        for (Extra e : inventory.extras().values()){
            extras.add(new Object[]{e.extraId(), e.name(), e.price(), e.addonPossible(), e.isActive(), e.isPriceFixed(), e.categoryId()});
        }
        inventoryJdbc.batchUpdate(INSERT_EXTRA, extras);

        List<Object[]> beds = new ArrayList<>();
        for (Bed b : inventory.beds().values()){
            beds.add(new Object[]{b.bedId(), b.width(), b.height(), b.capacity(), b.name()});
        }
        inventoryJdbc.batchUpdate(INSERT_BED, beds);

        List<Object[]> variants = new ArrayList<>();
        for (RoomTypeVariant v : inventory.variants().values()){
            variants.add(new Object[]{v.variantId(), v.roomTypeId(), v.variantName(), v.extraPrice(), v.isActive(), v.isPriceFixed()});
        }
        inventoryJdbc.batchUpdate(INSERT_VARIANT, variants);

        List<Object[]> rooms = new ArrayList<>();
        for (Room r : inventory.rooms().values()){
            rooms.add(new Object[]{r.roomId(), r.roomTypeId(), r.roomNumber(), r.isActive()});
        }
        inventoryJdbc.batchUpdate(INSERT_ROOM, rooms);

        List<Object[]> occupied = new ArrayList<>();
        for (OccupiedRoom o : inventory.occupiedRooms().values()){
            occupied.add(new Object[]{o.occupiedId(), o.roomId(), o.fromTime(), o.toTime(), o.booked()});
        }
        inventoryJdbc.batchUpdate(INSERT_OCCUPIED, occupied);

        List<Object[]> roomIncludes = new ArrayList<>();
        for (RoomIncludes i : inventory.roomIncludes()){
            roomIncludes.add(new Object[]{i.id().getItemId(), i.id().getIncludedItemId(), i.amount(), i.showAmount()});
        }
        inventoryJdbc.batchUpdate(INSERT_ROOM_INCLUDES, roomIncludes);

        List<Object[]> variantIncludes = new ArrayList<>();
        for (VariantIncludes i : inventory.variantIncludes()){
            variantIncludes.add(new Object[]{i.id().getItemId(), i.id().getIncludedItemId(), i.amount(), i.showAmount()});
        }
        inventoryJdbc.batchUpdate(INSERT_VARIANT_INCLUDES, variantIncludes);

        List<Object[]> roomBeds = new ArrayList<>();
        for (RoomBed b : inventory.roomBeds()){
            roomBeds.add(new Object[]{b.id().getItemId(), b.id().getIncludedItemId(), b.amount()});
        }
        inventoryJdbc.batchUpdate(INSERT_ROOM_BED, roomBeds);

        List<Object[]> images = new ArrayList<>();
        for (ImageData i : inventory.images()){
            images.add(new Object[]{i.imageId(), i.roomTypeId(), i.fileName(), i.imageText(), i.altText(), i.isPrimary()});
        }
        inventoryJdbc.batchUpdate(INSERT_IMAGE, images);
    }

    private InventoryContent createInventory(String imageExtension){
        Map<RoomTypeData, RoomType> roomTypes = new EnumMap<>(RoomTypeData.class);
        for (RoomTypeData data : RoomTypeData.values()){
            roomTypes.put(data, data.get());
        }

        Map<BedData, Bed> beds = new EnumMap<>(BedData.class);
        for (BedData data : BedData.values()){
            beds.put(data, data.get());
        }

        Map<ExtraCategoryData, ExtraCategory> extraCategories = new EnumMap<>(ExtraCategoryData.class);
        for (ExtraCategoryData data : ExtraCategoryData.values()){
            extraCategories.put(data, data.get());
        }

        Map<ExtraData, Extra> extras = new EnumMap<>(ExtraData.class);
        for (ExtraData data : ExtraData.values()){
            extras.put(data, data.get());
        }

        Map<RoomTypeVariantData, RoomTypeVariant> variants = new EnumMap<>(RoomTypeVariantData.class);
        for (RoomTypeVariantData data : RoomTypeVariantData.values()){
            RoomTypeData roomTypeData = roomTypeOf(data.name());
            RoomType roomType = roomTypes.get(roomTypeData);
            variants.put(data, data.get(roomType));
        }

        Map<RoomData, Room> rooms = new EnumMap<>(RoomData.class);
        for (RoomData data : RoomData.values()){
            RoomTypeData roomTypeData = roomTypeOf(data);
            RoomType roomType = roomTypes.get(roomTypeData);
            rooms.put(data, data.get(roomType.roomTypeId()));
        }

        Map<OccupiedRoomData, OccupiedRoom> occupiedRooms = new EnumMap<>(OccupiedRoomData.class);
        for (OccupiedRoomData data : OccupiedRoomData.values()){
            RoomData roomData = roomOf(data);
            Room room = rooms.get(roomData);
            occupiedRooms.put(data, data.get(room));
        }

        List<RoomBed> roomBeds = new ArrayList<>();
        for (RoomBedData data : RoomBedData.values()){
            RoomTypeData roomTypeData = roomTypeOf(data.name());
            RoomType roomType = roomTypes.get(roomTypeData);
            BedData bedData = bedOf(data);
            Bed bed = beds.get(bedData);
            roomBeds.add(data.get(roomType.roomTypeId(), bed.bedId()));
        }

        List<RoomIncludes> roomIncludes = new ArrayList<>();
        for (RoomIncludesData data : RoomIncludesData.values()){
            RoomTypeData roomTypeData = roomTypeOf(data.name());
            RoomType roomType = roomTypes.get(roomTypeData);
            // T2_SEA_VIEW -> SEA_VIEW
            String extraName = data.name().substring(3);
            ExtraData extraData = ExtraData.valueOf(extraName);
            Extra extra = extras.get(extraData);
            roomIncludes.add(data.get(roomType.roomTypeId(), extra.extraId()));
        }

        List<VariantIncludes> variantIncludes = new ArrayList<>();
        for (VariantIncludesData data : VariantIncludesData.values()){
            RoomTypeVariantData variantData = variantOf(data);
            RoomTypeVariant variant = variants.get(variantData);
            ExtraData extraData = extraOf(data);
            Extra extra = extras.get(extraData);
            variantIncludes.add(data.get(variant.variantId(), extra.extraId()));
        }

        List<ImageData> images = new ArrayList<>();
        for (com.example.dbseeding.data.inventoryData.ImageData data : com.example.dbseeding.data.inventoryData.ImageData.values()){
            RoomTypeData roomTypeData = roomTypeOf(data.name());
            RoomType roomType = roomTypes.get(roomTypeData);
            images.add(data.get(roomType.roomTypeId(), imageExtension));
        }

        return new InventoryContent(roomTypes, variants, rooms, beds, extraCategories, extras, occupiedRooms,
                roomBeds, roomIncludes, variantIncludes, images);
    }

    // "T2_..." -> ROOMTYPE2
    private static RoomTypeData roomTypeOf(String constantName){
        String number = constantName.substring(1, 2);
        return RoomTypeData.valueOf("ROOMTYPE" + number);
    }

    private static RoomTypeData roomTypeOf(RoomData room){
        return switch (room){
            case ROOM1 -> RoomTypeData.ROOMTYPE1;
            case ROOM2 -> RoomTypeData.ROOMTYPE2;
            case ROOM3 -> RoomTypeData.ROOMTYPE3;
            case ROOM4 -> RoomTypeData.ROOMTYPE4;
        };
    }

    private static RoomData roomOf(OccupiedRoomData occupied){
        return switch (occupied){
            case OCCUPIED6 -> RoomData.ROOM1;
            case OCCUPIED1, OCCUPIED2 -> RoomData.ROOM2;
            case OCCUPIED3, OCCUPIED7 -> RoomData.ROOM3;
            case OCCUPIED4, OCCUPIED5 -> RoomData.ROOM4;
        };
    }

    private static BedData bedOf(RoomBedData roomBed){
        return switch (roomBed){
            case T1_BED -> BedData.BED3;
            case T2_BED -> BedData.BED1;
            case T3_BED -> BedData.BED2;
            case T4_BED -> BedData.BED4;
        };
    }

    private static RoomTypeVariantData variantOf(VariantIncludesData includes){
        return switch (includes){
            case T1_BREAKFAST_BREAKFAST -> RoomTypeVariantData.T1_BREAKFAST;
            case T2_HALF_BOARD_HALF_BOARD -> RoomTypeVariantData.T2_HALF_BOARD;
            case T3_SPA_SPA_ACCESS -> RoomTypeVariantData.T3_SPA;
            case T4_FULL_BOARD_FULL_BOARD -> RoomTypeVariantData.T4_FULL_BOARD;
        };
    }

    private static ExtraData extraOf(VariantIncludesData includes){
        return switch (includes){
            case T1_BREAKFAST_BREAKFAST -> ExtraData.BREAKFAST;
            case T2_HALF_BOARD_HALF_BOARD -> ExtraData.HALF_BOARD;
            case T3_SPA_SPA_ACCESS -> ExtraData.SPA_ACCESS;
            case T4_FULL_BOARD_FULL_BOARD -> ExtraData.FULL_BOARD;
        };
    }

    /**
     * Builds the inventory and inserts it in the inventory database.
     *
     * @param imageExtension the extension of the uploaded image, without a dot, used in the image file names
     * @return the inserted inventory
     */
    public InventoryContent getAndInsertInventory(String imageExtension){
        InventoryContent inventory = createInventory(imageExtension);
        insertInDb(inventory);
        return inventory;
    }
}
