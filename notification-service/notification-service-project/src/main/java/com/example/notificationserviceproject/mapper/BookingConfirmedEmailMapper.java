package com.example.notificationserviceproject.mapper;

import com.example.notificationserviceproject.dto.email.EmailMessage;
import com.example.notificationserviceproject.dto.event.BookingConfirmedEvent;
import com.example.notificationserviceproject.dto.event.BookingConfirmedEvent.Extra;
import com.example.notificationserviceproject.dto.event.BookingConfirmedEvent.Room;
import com.example.notificationserviceproject.dto.user.UserContactInfo;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Builds the plain-text booking confirmation email. It shows no room numbers, booking id or other ids.
 */
@Component
public class BookingConfirmedEmailMapper {

    private static final String SUBJECT = "Your booking is confirmed";

    private static final String BODY_TEMPLATE = """
            Hi %s,

            Thank you for your booking. Here is an overview.

            Booked: %s (UTC)
            Stay:   %s

            Rooms
            %s
            Total: %s
            """;

    private static final String ROOM_TEMPLATE = """
            %d. %s, %s
               %s (%d %s)
            %s   Price: %s
            """;

    private static final String EXTRAS_LINE_TEMPLATE = "   Extras: %s\n";

    private static final DateTimeFormatter HOTEL_TIME_FORMAT =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private static final DateTimeFormatter BOOKED_AT_FORMAT = HOTEL_TIME_FORMAT.withZone(ZoneOffset.UTC);

    /**
     * Builds the confirmation email for a booking.
     *
     * @param event     the confirmed booking
     * @param recipient the guest's contact info
     * @return the email, addressed to the guest
     */
    public EmailMessage toEmailMessage(BookingConfirmedEvent event, UserContactInfo recipient) {
        String to = recipient.email();
        String body = buildBody(event, recipient);
        return new EmailMessage(to, SUBJECT, body);
    }

    /**
     * Builds the full body text: greeting, booking time, stay, each room and the total.
     *
     * @param event     the confirmed booking
     * @param recipient the guest's contact info
     * @return the body text
     */
    private static String buildBody(BookingConfirmedEvent event, UserContactInfo recipient) {
        String currency = event.currency();
        Instant bookedAtInstant = event.bookedAt();
        LocalDateTime stayFrom = event.from();
        LocalDateTime stayTo = event.to();
        List<Room> rooms = event.rooms();

        String firstName = recipient.firstName();
        String bookedAt = BOOKED_AT_FORMAT.format(bookedAtInstant);
        String stay = formatPeriod(stayFrom, stayTo);
        String roomList = formatRooms(rooms, currency);
        int bookingTotal = event.total();
        String total = formatPrice(bookingTotal, currency);

        return BODY_TEMPLATE.formatted(firstName, bookedAt, stay, roomList, total);
    }

    /**
     * Formats the rooms as a numbered list, with a blank line between rooms.
     *
     * @param rooms    the booked rooms
     * @param currency the currency of the prices
     * @return the room list
     */
    private static String formatRooms(List<Room> rooms, String currency) {
        List<String> formattedRooms = new ArrayList<>();
        for (int index = 0; index < rooms.size(); index++) {
            Room room = rooms.get(index);
            int position = index + 1;
            String formattedRoom = formatRoom(position, room, currency);
            formattedRooms.add(formattedRoom);
        }
        return String.join("\n", formattedRooms);
    }

    /**
     * Formats one room: its type and variant, its stay, its extras line (left out when it has none) and its price.
     *
     * @param position the room's number in the list, starting at 1
     * @param room     the room
     * @param currency the currency of the price
     * @return the room's lines, each ending with a line break
     */
    private static String formatRoom(int position, Room room, String currency) {
        String roomType = room.roomType();
        String variant = room.variant();
        LocalDateTime roomFrom = room.from();
        LocalDateTime roomTo = room.to();
        int nights = room.nights();
        List<Extra> extras = room.extras();
        int roomTotal = room.total();

        String period = formatPeriod(roomFrom, roomTo);
        String nightsLabel = nights == 1 ? "night" : "nights";
        String extrasLine = formatExtrasLine(extras);
        String price = formatPrice(roomTotal, currency);

        return ROOM_TEMPLATE.formatted(position, roomType, variant, period, nights, nightsLabel, extrasLine, price);
    }

    /**
     * Formats a room's extras line, e.g. "   Extras: Parking × 1, Towels × 2", or nothing when it has no extras.
     *
     * @param extras the room's extras, may be {@code null} or empty
     * @return the line, ending with a line break, or an empty string
     */
    private static String formatExtrasLine(List<Extra> extras) {
        if (extras == null || extras.isEmpty()) {
            return "";
        }
        String extrasList = extras.stream()
                .map(BookingConfirmedEmailMapper::formatExtra)
                .collect(Collectors.joining(", "));
        return EXTRAS_LINE_TEMPLATE.formatted(extrasList);
    }

    /**
     * Formats one extra, e.g. "Parking × 1".
     *
     * @param extra the extra
     * @return the extra's name and amount
     */
    private static String formatExtra(Extra extra) {
        String name = extra.name();
        int amount = extra.amount();
        return "%s × %d".formatted(name, amount);
    }

    /**
     * Formats a period of hotel time, e.g. "5 Dec 2026, 15:00 – 8 Dec 2026, 12:00".
     *
     * @param from the start
     * @param to   the end
     * @return the period
     */
    private static String formatPeriod(LocalDateTime from, LocalDateTime to) {
        String start = HOTEL_TIME_FORMAT.format(from);
        String end = HOTEL_TIME_FORMAT.format(to);
        return start + " – " + end;
    }

    /**
     * Formats a price in whole units, e.g. "520 USD".
     *
     * @param amount   the price
     * @param currency the currency
     * @return the price with its currency
     */
    private static String formatPrice(int amount, String currency) {
        return amount + " " + currency;
    }
}
