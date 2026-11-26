package com.example.bookingserviceproject.mapper;

import com.example.bookingserviceproject.dto.inventory.InventoryPrimaryImage;
import com.example.bookingserviceproject.dto.inventory.InventoryVariant;
import com.example.bookingserviceproject.dto.response.ImageResponse;
import com.example.bookingserviceproject.dto.response.StaffBookingResponse;
import com.example.bookingserviceproject.dto.user.BasicUserInfo;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.BookingAddon;
import com.example.bookingserviceproject.model.BookingDetails;
import com.example.bookingserviceproject.model.BookingItem;
import com.example.bookingserviceproject.model.CancelledAddon;
import com.example.bookingserviceproject.model.CancelledBooking;
import com.example.bookingserviceproject.model.CancelledBy;
import com.example.bookingserviceproject.model.CancelledItem;
import com.example.bookingserviceproject.utils.RefundUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Converts a booking with its rooms, extras and cancellations into the
 * {@link StaffBookingResponse} shown to staff.
 * <p>
 * <b>Totals:</b> a room or extra cancelled on its own, at least
 * {@link RefundUtils#REFUND_DEADLINE} before the booking starts, is refunded,
 * and left out of the totals. An extra on such a room is too. Cancelling the
 * whole booking does not change the totals, so staff can still see what the
 * booking was worth.
 * <p>
 * <b>Who and when:</b> a room or extra shows its own cancellation. Without one,
 * an extra shows its room's, and a room shows the booking's (the umbrella).
 */
@Component
public class StaffBookingResMapper {
    private final UserResMapper userResMapper;

    /**
     * Creates the mapper with the mapper it uses for the guest.
     *
     * @param userResMapper mapper from the user-service's user information to the guest
     */
    public StaffBookingResMapper(UserResMapper userResMapper){
        this.userResMapper = userResMapper;
    }

    /**
     * Who cancelled something and when, taken from the cancellation that covers it.
     *
     * @param by who cancelled, or null if nothing covers it
     * @param at when it was cancelled, or null if nothing covers it
     */
    private record Cancellation(CancelledBy by, Instant at) {
        static final Cancellation NONE = new Cancellation(null, null);

        /**
         * @return true if a cancellation covers it
         */
        boolean isPresent(){
            return by != null;
        }
    }

    /**
     * Builds the response for a booking. The rooms and extras keep the order they are given in.
     *
     * @param details          the booking, its rooms (sorted) and extras (sorted), each with its cancellation
     * @param user             the user's basic information, or null if the user-service could not be asked
     * @param variants         the variants by variant id. A missing variant gets {@code includes} empty
     * @param imagesByRoomType the primary images by room type id. A missing one gets an image with null fields
     * @return the response object
     */
    public StaffBookingResponse toResponse(BookingDetails details, BasicUserInfo user,
                                           Map<UUID, InventoryVariant> variants,
                                           Map<UUID, InventoryPrimaryImage> imagesByRoomType){
        Booking booking = details.booking();
        // Grouping keeps the extras' order (by name) within each room
        Map<UUID, List<BookingAddon>> addonsByItem = details.addons().stream()
                .collect(Collectors.groupingBy(addon -> addon.getItem().getItemId()));
        CancelledBooking cancelledBooking = booking.getCancellation();
        Cancellation bookingCancellation = cancelledBooking == null ? Cancellation.NONE
                : new Cancellation(cancelledBooking.getCancelledBy(), cancelledBooking.getCancelledAt());

        List<StaffBookingResponse.Item> items = details.items().stream()
                .map(item -> toItem(
                        booking,
                        bookingCancellation,
                        item,
                        addonsByItem.getOrDefault(item.getItemId(), List.of()),
                        variants.get(item.getVariantId()),
                        imagesByRoomType.get(item.getRoomTypeId())))
                .toList();

        return new StaffBookingResponse(
                booking.getBookingId(),
                booking.getCreatedAt(),
                userResMapper.toResponse(booking.getUserId(), user),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getNights(),
                booking.getCurrency(),
                items.stream().mapToInt(StaffBookingResponse.Item::total).sum(),
                bookingCancellation.isPresent(),
                bookingCancellation.by(),
                bookingCancellation.at(),
                items);
    }

    /**
     * Builds the response for one booked room, with its extras and total.
     *
     * @param booking             the booking the room belongs to
     * @param bookingCancellation who cancelled the booking and when, or {@link Cancellation#NONE}
     * @param item                the booked room, with its own cancellation
     * @param addons              the room's extras, sorted, each with its own cancellation
     * @param variant             the room's variant from inventory, or null if it was not found or could not be fetched
     * @param image               the room type's primary image, or null if there is none or it could not be fetched
     * @return the response object
     */
    private StaffBookingResponse.Item toItem(Booking booking, Cancellation bookingCancellation, BookingItem item,
                                             List<BookingAddon> addons, InventoryVariant variant, InventoryPrimaryImage image){
        CancelledItem cancelledItem = item.getCancellation();
        Cancellation roomCancellation = cancelledItem == null ? bookingCancellation
                : new Cancellation(cancelledItem.getCancelledBy(), cancelledItem.getCancelledAt());
        boolean refunded = cancelledItem != null && RefundUtils.isRefunded(cancelledItem.getCancelledAt(), booking.getStartTime());

        int total = refunded ? 0 : item.getPrice();
        List<StaffBookingResponse.Extra> extras = new ArrayList<>(addons.size());
        for (BookingAddon addon : addons){
            CancelledAddon cancelledAddon = addon.getCancellation();
            boolean extraRefunded = refunded
                    || cancelledAddon != null && RefundUtils.isRefunded(cancelledAddon.getCancelledAt(), booking.getStartTime());
            if (!extraRefunded) total += addon.getPrice();
            extras.add(toExtra(addon, roomCancellation));
        }

        return new StaffBookingResponse.Item(
                item.getItemId(),
                item.getRoomNumber(),
                item.getRoomTypeId(),
                item.getRoomTypeName(),
                image == null ? ImageResponse.NONE : new ImageResponse(image.filePath(), image.altText()),
                toVariant(item, variant),
                item.getFromTime(),
                item.getToTime(),
                item.getNights(),
                item.getPrice(),
                total,
                roomCancellation.isPresent(),
                roomCancellation.by(),
                roomCancellation.at(),
                item.isCheckedIn(),
                item.isCheckedOut(),
                List.copyOf(extras));
    }

    /**
     * Builds the response for one extra on a booked room.
     *
     * @param addon            the extra, with its own cancellation
     * @param roomCancellation who cancelled its room and when (on its own, or with the booking), or {@link Cancellation#NONE}
     * @return the response object
     */
    private StaffBookingResponse.Extra toExtra(BookingAddon addon, Cancellation roomCancellation){
        CancelledAddon cancelledAddon = addon.getCancellation();
        Cancellation extraCancellation = cancelledAddon == null ? roomCancellation
                : new Cancellation(cancelledAddon.getCancelledBy(), cancelledAddon.getCancelledAt());
        return new StaffBookingResponse.Extra(
                addon.getExtraId(),
                addon.getName(),
                addon.getAmount(),
                addon.getPrice(),
                extraCancellation.isPresent(),
                extraCancellation.by(),
                extraCancellation.at());
    }

    /**
     * Builds a room's variant: the name as booked, and what it includes from inventory.
     *
     * @param item    the booked room
     * @param variant the variant from inventory, or null if it was not found or could not be fetched
     * @return the variant, with {@code includes} empty if inventory gave nothing
     */
    private StaffBookingResponse.Variant toVariant(BookingItem item, InventoryVariant variant){
        List<StaffBookingResponse.Include> includes = variant == null || variant.includes() == null ? List.of()
                : variant.includes().stream()
                        .map(include -> new StaffBookingResponse.Include(include.extraId(), include.name(), include.amount()))
                        .toList();
        return new StaffBookingResponse.Variant(item.getVariantId(), item.getVariantName(), includes);
    }
}
