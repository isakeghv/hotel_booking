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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class SeedingService {
    private static final String DEFAULT_IMAGE_EXTENSION = "jpg";

    private final AuthService authService;
    private final BookingService bookingService;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final ImageStorageService imageStorageService;

    public SeedingService(
            AuthService authService,
            BookingService bookingService,
            InventoryService inventoryService,
            NotificationService notificationService,
            PaymentService paymentService,
            UserService userService,
            ImageStorageService imageStorageService
    ){
        this.authService = authService;
        this.bookingService = bookingService;
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
        this.paymentService = paymentService;
        this.userService = userService;
        this.imageStorageService = imageStorageService;
    }

    public DbContent getDbContent(){
        List<UserCredentials> credentials = authService.getAndInsertUsers();
        List<User> users = userService.getAndInsertUsers(credentials);
        // No image is uploaded here: the image rows get file names, but no files are written
        InventoryContent inventory = inventoryService.getAndInsertInventory(DEFAULT_IMAGE_EXTENSION);
        BookingContent bookings = bookingService.getAndInsertBookings(users, inventory);
        List<Payment> payments = paymentService.getAndInsertPayments(bookings);
        List<NotificationEntry> notifications = notificationService.getAndInsertNotifications(users, bookings);
        return new DbContent(credentials, users, inventory, bookings, payments, notifications);
    }

    /**
     * Seeds all databases, and stores the uploaded image once for every seeded
     * room image, under each image's own file name ({@code <imageId>.<extension>}).
     *
     * @param image the image used for all seeded room images
     * @throws ResponseStatusException 409 if the databases are already seeded, 415 if the image type is not supported
     */
    public void seedDatabase(MultipartFile image){
        if (authService.hasContent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "The databases are already seeded");
        String imageExtension = imageStorageService.getExtension(image);

        List<UserCredentials> credentials = authService.getAndInsertUsers();
        List<User> users = userService.getAndInsertUsers(credentials);
        InventoryContent inventory = inventoryService.getAndInsertInventory(imageExtension);
        imageStorageService.storeCopies(image, inventory.images());
        BookingContent bookings = bookingService.getAndInsertBookings(users, inventory);
        List<Payment> payments = paymentService.getAndInsertPayments(bookings);
        List<NotificationEntry> notifications = notificationService.getAndInsertNotifications(users, bookings);
    }
}
