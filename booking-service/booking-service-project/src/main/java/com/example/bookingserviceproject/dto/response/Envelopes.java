package com.example.bookingserviceproject.dto.response;

import com.example.bookingserviceproject.dto.FieldError;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * The response bodies of the endpoints. Every response is an object with one
 * key, e.g. {@code {"cart": {...}}}. Each record here is one such body, so the
 * key and the content are typed, and Swagger shows the real structure.
 */
public final class Envelopes {

    private Envelopes(){}

    // ----- Cart -----

    /** Body when the cart is returned. */
    public record CartResult(CartResponse cart) {}

    /**
     * Body when rooms are added to the cart: the whole cart, the selection the
     * rooms were added in, and the extras that can be added to that selection.
     */
    public record AddRoomsResult(CartResponse cart, UUID selectionId, List<AddonCategoryResponse> addons) {}

    // ----- Bookings -----

    /** Body when one booking is returned. */
    public record BookingResult(BookingResponse booking) {}

    /** Body when one booked room is returned. */
    public record BookingItemResult(BookingItemResponse item) {}

    /** Body of the user's booking overviews. */
    public record MyBookingsResult(MyBookingsResponse bookings) {}

    // ----- Staff -----

    /** Body of the staff's list of bookings on a date. */
    public record StaffBookingsResult(List<StaffBookingOverview> bookings) {}

    /** Body when one booking is returned to staff. */
    public record StaffBookingResult(StaffBookingResponse booking) {}

    // ----- Errors -----

    /** Body of an error. The message can be shown to users. */
    public record ErrorResult(
            @Schema(description = "What went wrong", example = "Booking not found")
            String err) {}

    /** Body when the input is invalid: one entry per invalid field. */
    public record ValidationErrorResult(List<FieldError> err) {}
}
