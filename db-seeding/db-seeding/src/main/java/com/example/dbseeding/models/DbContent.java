package com.example.dbseeding.models;

import com.example.dbseeding.models.authModels.UserCredentials;
import com.example.dbseeding.models.bookingModels.BookingContent;
import com.example.dbseeding.models.inventoryModels.InventoryContent;
import com.example.dbseeding.models.notificationModels.NotificationEntry;
import com.example.dbseeding.models.paymentModels.Payment;
import com.example.dbseeding.models.userModels.User;

import java.util.List;

public record DbContent(
        List<UserCredentials> credentials,
        List<User> users,
        InventoryContent inventory,
        BookingContent bookings,
        List<Payment> payments,
        List<NotificationEntry> notifications
) {}
