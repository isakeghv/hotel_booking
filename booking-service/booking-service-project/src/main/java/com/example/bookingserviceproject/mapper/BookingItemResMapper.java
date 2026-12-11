package com.example.bookingserviceproject.mapper;

import com.example.bookingserviceproject.dto.inventory.InventoryRoomType;
import com.example.bookingserviceproject.dto.inventory.InventoryVariant;
import com.example.bookingserviceproject.dto.response.BookingItemResponse;
import com.example.bookingserviceproject.dto.response.ImageResponse;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.BookingAddon;
import com.example.bookingserviceproject.model.BookingDetails;
import com.example.bookingserviceproject.model.BookingItem;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Converts one booked room, with its extras and what inventory says the room
 * type and variant include, into a {@link BookingItemResponse}.
 */
@Component
public class BookingItemResMapper {

    /**
     * Builds the response for one booked room.
     *
     * @param details  the booking the room belongs to, with its rooms, extras and cancellations
     * @param item     the booked room, one of {@code details.items()}
     * @param roomType the room type from inventory, or null if it could not be fetched
     * @param variant  the variant from inventory, or null if it could not be fetched
     * @return the response object
     */
    public BookingItemResponse toResponse(BookingDetails details, BookingItem item,
                                          InventoryRoomType roomType, InventoryVariant variant){
        Booking booking = details.booking();
        // A cancelled booking is an umbrella: its rooms count as cancelled, and so do the extras of a cancelled room
        boolean cancelled = booking.isCancelled() || item.isCancelledOnItsOwn();

        List<BookingAddon> addons = details.addons().stream()
                .filter(addon -> addon.getItem().getItemId().equals(item.getItemId()))
                .sorted(Comparator.comparing(BookingAddon::getName))
                .toList();
        List<BookingItemResponse.Extra> extras = addons.stream()
                .map(addon -> toExtra(addon, cancelled || addon.isCancelledOnItsOwn()))
                .toList();

        int extrasPrice = addons.stream().mapToInt(BookingAddon::getPrice).sum();
        int activeTotal = cancelled ? 0 : details.activeAmountOf(item);
        BookingItemResponse.Price price = new BookingItemResponse.Price(
                item.getPrice(), extrasPrice, item.getPrice() + extrasPrice, activeTotal);
        BookingItemResponse.Status status = new BookingItemResponse.Status(cancelled, item.isCheckedIn(), item.isCheckedOut());
        BookingItemResponse.RoomType roomTypeResponse = toRoomType(item, roomType);
        BookingItemResponse.Variant variantResponse = toVariant(item, variant);

        return new BookingItemResponse(
                item.getItemId(),
                booking.getBookingId(),
                booking.getCurrency(),
                item.getFromTime(),
                item.getToTime(),
                item.getNights(),
                status,
                roomTypeResponse,
                variantResponse,
                extras,
                price);
    }

    /**
     * Builds the room type part. The id and name are as booked; the rest comes from inventory.
     *
     * @param item     the booked room
     * @param roomType the room type from inventory, or null if it could not be fetched
     * @return the room type, with null capacity, beds and includes if inventory gave nothing
     */
    private BookingItemResponse.RoomType toRoomType(BookingItem item, InventoryRoomType roomType){
        if (roomType == null){
            return new BookingItemResponse.RoomType(
                    item.getRoomTypeId(), item.getRoomTypeName(), null, ImageResponse.NONE, null, null);
        }

        // Inventory calls a bed's length its height
        List<BookingItemResponse.Bed> beds = roomType.beds().stream()
                .map(bed -> new BookingItemResponse.Bed(bed.name(), bed.width(), bed.height(), bed.capacity(), bed.amount()))
                .toList();
        List<BookingItemResponse.Include> includes = roomType.includes().stream()
                .map(include -> new BookingItemResponse.Include(include.extraId(), include.name(), include.amount()))
                .toList();
        ImageResponse image = toPrimaryImage(roomType.images());

        return new BookingItemResponse.RoomType(
                item.getRoomTypeId(),
                item.getRoomTypeName(),
                roomType.capacity(),
                image,
                beds,
                includes);
    }

    /**
     * Finds the primary image among a room type's images.
     *
     * @param images the room type's images
     * @return the primary image, or {@link ImageResponse#NONE} if there is none
     */
    private ImageResponse toPrimaryImage(List<InventoryRoomType.Image> images){
        return images.stream()
                .filter(InventoryRoomType.Image::primary)
                .findFirst()
                .map(image -> new ImageResponse(image.filePath(), image.altText()))
                .orElse(ImageResponse.NONE);
    }

    /**
     * Builds the variant part. The id and name are as booked; the includes come from inventory.
     *
     * @param item    the booked room
     * @param variant the variant from inventory, or null if it could not be fetched
     * @return the variant, with null includes if inventory gave nothing
     */
    private BookingItemResponse.Variant toVariant(BookingItem item, InventoryVariant variant){
        List<BookingItemResponse.Include> includes = variant == null ? null : variant.includes().stream()
                .map(include -> new BookingItemResponse.Include(include.extraId(), include.name(), include.amount()))
                .toList();
        return new BookingItemResponse.Variant(item.getVariantId(), item.getVariantName(), includes);
    }

    /**
     * Builds the response for one extra on the room.
     *
     * @param addon     the extra
     * @param cancelled true if the extra is cancelled
     * @return the response object
     */
    private BookingItemResponse.Extra toExtra(BookingAddon addon, boolean cancelled){
        return new BookingItemResponse.Extra(addon.getExtraId(), addon.getName(), addon.getAmount(), addon.getPrice(), cancelled);
    }
}
