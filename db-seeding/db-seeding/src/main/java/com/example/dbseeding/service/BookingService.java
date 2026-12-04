package com.example.dbseeding.service;

import com.example.dbseeding.data.authData.CredentialsData;
import com.example.dbseeding.data.bookingData.BookingAddonData;
import com.example.dbseeding.data.bookingData.BookingData;
import com.example.dbseeding.data.bookingData.BookingItemData;
import com.example.dbseeding.data.inventoryData.ExtraData;
import com.example.dbseeding.data.inventoryData.OccupiedRoomData;
import com.example.dbseeding.data.inventoryData.RoomTypeVariantData;
import com.example.dbseeding.models.bookingModels.Booking;
import com.example.dbseeding.models.bookingModels.BookingAddon;
import com.example.dbseeding.models.bookingModels.BookingContent;
import com.example.dbseeding.models.bookingModels.BookingItem;
import com.example.dbseeding.models.inventoryModels.Extra;
import com.example.dbseeding.models.inventoryModels.InventoryContent;
import com.example.dbseeding.models.inventoryModels.OccupiedRoom;
import com.example.dbseeding.models.inventoryModels.RoomTypeVariant;
import com.example.dbseeding.models.userModels.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class BookingService {
    private static final String INSERT_BOOKING = """
        INSERT INTO bookings (booking_id, user_id, start_time, end_time, total_price, currency, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)""";
    private static final String INSERT_ITEM = """
        INSERT INTO booking_items (item_id, booking_id, room_number, room_type_id, room_type_name, variant_id,
                                   variant_name, from_time, to_time, price, checked_in, checked_out)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String INSERT_ADDON = """
        INSERT INTO booking_addons (addon_id, booking_id, item_id, extra_id, name, amount, price)
        VALUES (?, ?, ?, ?, ?, ?, ?)""";

    private final JdbcTemplate bookingJdbc;

    public BookingService(@Qualifier("bookingJdbcTemplate") JdbcTemplate bookingJdbc){
        this.bookingJdbc = bookingJdbc;
    }

    private void insertInDb(BookingContent bookings){
        List<Object[]> bookingRows = new ArrayList<>();
        for (Booking b : bookings.bookings().values()){
            Timestamp createdAt = Timestamp.from(b.createdAt());
            bookingRows.add(new Object[]{b.bookingId(), b.userId(), b.startTime(), b.endTime(), b.totalPrice(), b.currency(), createdAt});
        }
        bookingJdbc.batchUpdate(INSERT_BOOKING, bookingRows);

        List<Object[]> itemRows = new ArrayList<>();
        for (BookingItem i : bookings.items().values()){
            itemRows.add(new Object[]{i.itemId(), i.booking().bookingId(), i.roomNumber(), i.roomTypeId(), i.roomTypeName(),
                    i.variantId(), i.variantName(), i.fromTime(), i.toTime(), i.price(), i.checkedIn(), i.checkedOut()});
        }
        bookingJdbc.batchUpdate(INSERT_ITEM, itemRows);

        List<Object[]> addonRows = new ArrayList<>();
        for (BookingAddon a : bookings.addons().values()){
            addonRows.add(new Object[]{a.addonId(), a.booking().bookingId(), a.item().itemId(), a.extraId(), a.name(), a.amount(), a.price()});
        }
        bookingJdbc.batchUpdate(INSERT_ADDON, addonRows);
    }

    private BookingContent createBookings(List<User> users, InventoryContent inventory){
        Map<BookingData, Booking> bookings = new EnumMap<>(BookingData.class);
        for (BookingData data : BookingData.values()){
            CredentialsData customer = customerOf(data);
            User user = users.get(customer.ordinal());
            int totalPrice = totalPriceOf(data);
            bookings.put(data, data.with(user.userId(), totalPrice));
        }

        Map<BookingItemData, BookingItem> items = new EnumMap<>(BookingItemData.class);
        for (BookingItemData data : BookingItemData.values()){

            BookingData bookingData = BookingData.values()[data.ordinal()];
            OccupiedRoomData occupiedData = OccupiedRoomData.values()[data.ordinal()];
            Booking booking = bookings.get(bookingData);
            OccupiedRoom occupied = inventory.occupiedRooms().get(occupiedData);
            RoomTypeVariantData variantData = variantOf(data);
            RoomTypeVariant variant = inventory.variants().get(variantData);
            BookingItem item = data.with(occupied.occupiedId(), booking, variant.roomTypeId(), variant.variantId());
            items.put(data, item);
        }

        Map<BookingAddonData, BookingAddon> addons = new EnumMap<>(BookingAddonData.class);
        for (BookingAddonData data : BookingAddonData.values()){
            BookingItemData itemData = itemOf(data);
            BookingItem item = items.get(itemData);
            ExtraData extraData = extraOf(data);
            Extra extra = inventory.extras().get(extraData);
            BookingAddon addon = data.with(item.booking(), item, extra.extraId());
            addons.put(data, addon);
        }

        return new BookingContent(bookings, items, addons);
    }

    private static CredentialsData customerOf(BookingData booking){
        return switch (booking){
            case BOOKING1 -> CredentialsData.JOHN;
            case BOOKING2 -> CredentialsData.MARTIN;
            case BOOKING3 -> CredentialsData.SANDRA;
            case BOOKING4 -> CredentialsData.WILL;
            case BOOKING5 -> CredentialsData.ERIKA;
            case BOOKING6 -> CredentialsData.CHRIS;
            case BOOKING7 -> CredentialsData.LISA;
        };
    }

    // The items' prices plus their extras
    private static int totalPriceOf(BookingData booking){
        return switch (booking){
            case BOOKING1 -> 1795;
            case BOOKING2 -> 600;
            case BOOKING3 -> 900;
            case BOOKING4 -> 400;
            case BOOKING5 -> 1630;
            case BOOKING6 -> 3150;
            case BOOKING7 -> 1000;
        };
    }

    private static RoomTypeVariantData variantOf(BookingItemData item){
        return switch (item){
            case ITEM1 -> RoomTypeVariantData.T2_HALF_BOARD;
            case ITEM2 -> RoomTypeVariantData.T2_STANDARD;
            case ITEM3 -> RoomTypeVariantData.T3_SPA;
            case ITEM4 -> RoomTypeVariantData.T4_STANDARD;
            case ITEM5 -> RoomTypeVariantData.T4_FULL_BOARD;
            case ITEM6 -> RoomTypeVariantData.T1_BREAKFAST;
            case ITEM7 -> RoomTypeVariantData.T3_STANDARD;
        };
    }

    private static BookingItemData itemOf(BookingAddonData addon){
        return switch (addon){
            case ADDON1, ADDON2 -> BookingItemData.ITEM1;
            case ADDON3 -> BookingItemData.ITEM3;
            case ADDON4 -> BookingItemData.ITEM5;
            case ADDON5 -> BookingItemData.ITEM6;
            case ADDON6 -> BookingItemData.ITEM7;
        };
    }

    private static ExtraData extraOf(BookingAddonData addon){
        return switch (addon){
            case ADDON1 -> ExtraData.PARKING;
            case ADDON2 -> ExtraData.EXTRA_PILLOW;
            case ADDON3 -> ExtraData.AIRPORT_TRANSFER;
            case ADDON4 -> ExtraData.BABY_CRIB;
            case ADDON5 -> ExtraData.GYM_ACCESS;
            case ADDON6 -> ExtraData.BIKE_RENTAL;
        };
    }

    public BookingContent getAndInsertBookings(List<User> users, InventoryContent inventory){
        BookingContent bookings = createBookings(users, inventory);
        insertInDb(bookings);
        return bookings;
    }
}
