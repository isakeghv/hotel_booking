package com.example.dbseeding.data.bookingData;

import com.example.dbseeding.models.bookingModels.Booking;
import com.example.dbseeding.models.bookingModels.BookingItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public enum BookingItemData {
    ITEM1(202, "Double bed room", "Half board",         LocalDate.now().plusDays(5).atTime(15, 0), LocalDate.now().plusDays(12).atTime(12, 0), 1575), // BOOKING1, OCCUPIED1, ROOMTYPE2, T2_HALF_BOARD
    ITEM2(202, "Double bed room", "Standard",           LocalDate.now().plusDays(2).atTime(15, 0), LocalDate.now().plusDays(5).atTime(12, 0),  600),  // BOOKING2, OCCUPIED2, ROOMTYPE2, T2_STANDARD
    ITEM3(203, "Single bed room", "Spa package",        LocalDate.now().plusDays(4).atTime(15, 0), LocalDate.now().plusDays(8).atTime(12, 0),  850),  // BOOKING3, OCCUPIED3, ROOMTYPE3, T3_SPA
    ITEM4(204, "Single bed room", "Standard",           LocalDate.now().plusDays(5).atTime(15, 0), LocalDate.now().plusDays(7).atTime(12, 0),  400),  // BOOKING4, OCCUPIED4, ROOMTYPE4, T4_STANDARD
    ITEM5(204, "Single bed room", "Full board",         LocalDate.now().plusDays(7).atTime(15, 0), LocalDate.now().plusDays(14).atTime(12, 0), 1610), // BOOKING5, OCCUPIED5, ROOMTYPE4, T4_FULL_BOARD
    ITEM6(201, "Single bed room", "Breakfast included", LocalDate.now().plusDays(1).atTime(15, 0), LocalDate.now().plusDays(15).atTime(12, 0), 3010), // BOOKING6, OCCUPIED6, ROOMTYPE1, T1_BREAKFAST
    ITEM7(203, "Single bed room", "Standard",           LocalDate.now().plusDays(9).atTime(15, 0), LocalDate.now().plusDays(13).atTime(12, 0), 800);  // BOOKING7, OCCUPIED7, ROOMTYPE3, T3_STANDARD

    private final int roomNumber;
    private final String roomTypeName, variantName;
    private final LocalDateTime fromTime, toTime;
    private final int price;

    BookingItemData(int roomNumber, String roomTypeName, String variantName, LocalDateTime fromTime, LocalDateTime toTime, int price) {
        this.roomNumber = roomNumber;
        this.roomTypeName = roomTypeName;
        this.variantName = variantName;
        this.fromTime = fromTime;
        this.toTime = toTime;
        this.price = price;
    }

    public BookingItem with(UUID itemId, Booking booking, UUID roomTypeId, UUID variantId) {
        return new BookingItem(itemId, booking, roomNumber, roomTypeId, roomTypeName, variantId, variantName, fromTime, toTime, price, false, false);
    }
}
