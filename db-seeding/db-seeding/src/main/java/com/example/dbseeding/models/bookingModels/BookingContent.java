package com.example.dbseeding.models.bookingModels;

import com.example.dbseeding.data.bookingData.BookingAddonData;
import com.example.dbseeding.data.bookingData.BookingData;
import com.example.dbseeding.data.bookingData.BookingItemData;

import java.util.Map;

public record BookingContent(
        Map<BookingData, Booking> bookings,
        Map<BookingItemData, BookingItem> items,
        Map<BookingAddonData, BookingAddon> addons
) {}