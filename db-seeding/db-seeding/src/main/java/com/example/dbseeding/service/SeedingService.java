package com.example.dbseeding.service;

import com.example.dbseeding.models.DbContent;
import com.example.dbseeding.models.authModels.UserCredentials;
import com.example.dbseeding.models.bookingModels.BookingContent;
import com.example.dbseeding.models.inventoryModels.InventoryContent;
import com.example.dbseeding.models.notificationModels.NotificationEntry;
import com.example.dbseeding.models.paymentModels.Payment;
import com.example.dbseeding.models.userModels.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class SeedingService {
    private final AuthService authService;
    private final BookingService bookingService;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    private final PaymentService paymentService;
    private final UserService userService;

    public SeedingService(
            AuthService authService,
            BookingService bookingService,
            InventoryService inventoryService,
            NotificationService notificationService,
            PaymentService paymentService,
            UserService userService
    ){
        this.authService = authService;
        this.bookingService = bookingService;
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
        this.paymentService = paymentService;
        this.userService = userService;
    }

    public DbContent getDbContent(){
        List<UserCredentials> credentials = authService.getAndInsertUsers();
        List<User> users = userService.getAndInsertUsers(credentials);
        InventoryContent inventory = inventoryService.getAndInsertInventory();
        BookingContent bookings = bookingService.getAndInsertBookings(users, inventory);
        List<Payment> payments = paymentService.getAndInsertPayments(bookings);
        List<NotificationEntry> notifications = notificationService.getAndInsertNotifications(users, bookings);
        return new DbContent(credentials, users, inventory, bookings, payments, notifications);
    }

    public void seedDatabase(){
        if (authService.hasContent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "The databases are already seeded");
        List<UserCredentials> credentials = authService.getAndInsertUsers();
        List<User> users = userService.getAndInsertUsers(credentials);
        InventoryContent inventory = inventoryService.getAndInsertInventory();
        BookingContent bookings = bookingService.getAndInsertBookings(users, inventory);
        List<Payment> payments = paymentService.getAndInsertPayments(bookings);
        List<NotificationEntry> notifications = notificationService.getAndInsertNotifications(users, bookings);
    }
}
