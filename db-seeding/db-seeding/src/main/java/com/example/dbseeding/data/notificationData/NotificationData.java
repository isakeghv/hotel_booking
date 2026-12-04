package com.example.dbseeding.data.notificationData;

import com.example.dbseeding.models.bookingModels.Booking;
import com.example.dbseeding.models.bookingModels.BookingAddon;
import com.example.dbseeding.models.bookingModels.BookingItem;
import com.example.dbseeding.models.notificationModels.NotificationEntry;
import com.example.dbseeding.models.userModels.User;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public enum NotificationData {
    NOTIFICATION1(UUID.randomUUID()), // BOOKING1, JOHN
    NOTIFICATION2(UUID.randomUUID()), // BOOKING2, MARTIN
    NOTIFICATION3(UUID.randomUUID()), // BOOKING3, SANDRA
    NOTIFICATION4(UUID.randomUUID()), // BOOKING4, WILL
    NOTIFICATION5(UUID.randomUUID()), // BOOKING5, ERIKA
    NOTIFICATION6(UUID.randomUUID()), // BOOKING6, CHRIS
    NOTIFICATION7(UUID.randomUUID()); // BOOKING7, LISA

    private static final String TYPE = "BOOKING_CONFIRMED";
    private static final String STATUS = "ACCEPTED";
    private static final String SUBJECT = "Your booking is confirmed";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter BOOKED_FORMAT = DATE_FORMAT.withZone(ZoneOffset.UTC);

    private static final String BODY_TEMPLATE = """
            Hi %s,

            Thank you for your booking. Here is an overview.

            Booked: %s (UTC)
            Stay:   %s – %s

            Rooms
            1. %s, %s
               %s – %s (%d %s)
            %s   Price: %d %s

            Total: %d %s""";

    private final UUID emailId;

    NotificationData(UUID emailId) {
        this.emailId = emailId;
    }

    public NotificationEntry with(User user, Booking booking, BookingItem item, List<BookingAddon> addons) {
        String bookedAt = BOOKED_FORMAT.format(booking.createdAt());
        String stayFrom = DATE_FORMAT.format(booking.startTime());
        String stayTo = DATE_FORMAT.format(booking.endTime());
        String roomFrom = DATE_FORMAT.format(item.fromTime());
        String roomTo = DATE_FORMAT.format(item.toTime());

        LocalDate fromDate = item.fromTime().toLocalDate();
        LocalDate toDate = item.toTime().toLocalDate();
        long nights = ChronoUnit.DAYS.between(fromDate, toDate);
        String nightsWord = nights == 1 ? "night" : "nights";

        List<String> extras = new ArrayList<>();
        int roomPrice = item.price();
        for (BookingAddon addon : addons){
            extras.add(addon.name() + " × " + addon.amount());
            roomPrice += addon.price();
        }
        String extrasLine = extras.isEmpty() ? "" : "   Extras: " + String.join(", ", extras) + "\n";

        String body = BODY_TEMPLATE.formatted(user.firstName(), bookedAt, stayFrom, stayTo,
                item.roomTypeName(), item.variantName(), roomFrom, roomTo, nights, nightsWord,
                extrasLine, roomPrice, booking.currency(), booking.totalPrice(), booking.currency());
        String providerMessageId = UUID.randomUUID().toString();

        return new NotificationEntry(emailId, TYPE, booking.userId(), booking.bookingId(), user.email(),
                user.firstName(), user.lastName(), SUBJECT, body, STATUS, providerMessageId, null,
                booking.createdAt(), booking.createdAt());
    }
}
