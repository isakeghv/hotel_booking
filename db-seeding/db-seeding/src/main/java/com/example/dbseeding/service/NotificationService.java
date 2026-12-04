package com.example.dbseeding.service;

import com.example.dbseeding.data.bookingData.BookingData;
import com.example.dbseeding.data.bookingData.BookingItemData;
import com.example.dbseeding.data.notificationData.NotificationData;
import com.example.dbseeding.models.bookingModels.Booking;
import com.example.dbseeding.models.bookingModels.BookingAddon;
import com.example.dbseeding.models.bookingModels.BookingContent;
import com.example.dbseeding.models.bookingModels.BookingItem;
import com.example.dbseeding.models.notificationModels.NotificationEntry;
import com.example.dbseeding.models.userModels.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    private static final String INSERT_EMAIL = """
        INSERT INTO emails (email_id, type, user_id, booking_id, recipient_email, recipient_first_name, recipient_last_name,
                            subject, body, status, provider_message_id, failure_reason, created_at, sent_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

    private final JdbcTemplate notificationJdbc;

    public NotificationService(@Qualifier("notificationJdbcTemplate") JdbcTemplate notificationJdbc){
        this.notificationJdbc = notificationJdbc;
    }

    private void insertInDb(List<NotificationEntry> notifications){
        List<Object[]> rows = new ArrayList<>();
        for (NotificationEntry n : notifications){
            Timestamp createdAt = Timestamp.from(n.createdAt());
            Timestamp sentAt = n.sentAt() == null ? null : Timestamp.from(n.sentAt());
            rows.add(new Object[]{n.emailId(), n.type(), n.userId(), n.bookingId(), n.recipientEmail(), n.recipientFirstName(),
                    n.recipientLastName(), n.subject(), n.body(), n.status(), n.providerMessageId(), n.failureReason(),
                    createdAt, sentAt});
        }
        notificationJdbc.batchUpdate(INSERT_EMAIL, rows);
    }

    private List<NotificationEntry> createNotifications(List<User> users, BookingContent bookings){
        List<NotificationEntry> notifications = new ArrayList<>();
        for (NotificationData data : NotificationData.values()){

            BookingData bookingData = BookingData.values()[data.ordinal()];
            BookingItemData itemData = BookingItemData.values()[data.ordinal()];
            Booking booking = bookings.bookings().get(bookingData);
            BookingItem item = bookings.items().get(itemData);
            User user = userOf(users, booking.userId());
            List<BookingAddon> addons = addonsOf(bookings, item.itemId());
            NotificationEntry notification = data.with(user, booking, item, addons);
            notifications.add(notification);
        }
        return notifications;
    }

    private static User userOf(List<User> users, UUID userId){
        for (User user : users){
            if (user.userId().equals(userId)) return user;
        }
        throw new IllegalStateException("No seeded user with id " + userId);
    }

    private static List<BookingAddon> addonsOf(BookingContent bookings, UUID itemId){
        List<BookingAddon> addons = new ArrayList<>();
        for (BookingAddon addon : bookings.addons().values()){
            if (addon.item().itemId().equals(itemId)) addons.add(addon);
        }
        return addons;
    }

    public List<NotificationEntry> getAndInsertNotifications(List<User> users, BookingContent bookings){
        List<NotificationEntry> notifications = createNotifications(users, bookings);
        insertInDb(notifications);
        return notifications;
    }
}
