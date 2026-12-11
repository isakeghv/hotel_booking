package com.example.bookingserviceproject.controller;

import com.example.bookingserviceproject.dto.request.ReviewConfirmBooking;
import com.example.bookingserviceproject.dto.response.BookingItemResponse;
import com.example.bookingserviceproject.dto.response.BookingResponse;
import com.example.bookingserviceproject.dto.response.Envelopes;
import com.example.bookingserviceproject.dto.response.MyBookingsResponse;
import com.example.bookingserviceproject.service.BookingService;
import com.example.bookingserviceproject.service.CancellationService;
import com.example.bookingserviceproject.service.CheckoutService;
import com.example.bookingserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for the signed-in user's bookings. The user is always taken
 * from the {@code X-User-Id} header set by the gateway, never from the body or path.
 */
@Tag(name = "Bookings")
@RestController
@RequestMapping("/api/booking")
public class BookingController {
    private final CheckoutService checkoutService;
    private final BookingService bookingService;
    private final CancellationService cancellationService;

    /**
     * Creates the controller with the services it delegates to.
     *
     * @param checkoutService     service that confirms bookings
     * @param bookingService      service that lists and looks up bookings
     * @param cancellationService service that cancels bookings
     */
    public BookingController(CheckoutService checkoutService, BookingService bookingService, CancellationService cancellationService){
        this.checkoutService = checkoutService;
        this.bookingService = bookingService;
        this.cancellationService = cancellationService;
    }

    /**
     * Pays for the user's cart and saves it as a booking. What is booked, and
     * the price, always come from the cart.
     *
     * @param request the validated request: the card to pay with
     * @param userId  the id of the signed-in user, set by the gateway
     * @return a 201 response with the confirmed booking
     */
    @Operation(
            summary = "Confirm and pay for the cart",
            description = """
                    **Access: Customer.**

                    Charges the cart's total with the card through the payment-service, and saves the cart as a booking. \
                    What is booked, and the price, always come from the cart. The card details are never stored or logged.

                    A second confirm while the first runs (a double click, another tab) gets 409, so the cart is never paid twice. \
                    If the payment fails, the cart is open again, so the customer can try again.

                    **Response key:** `booking`.
                    """)
    @ApiResponse(responseCode = "201", description = "The booking was paid and saved")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid card details. `err` lists each invalid field with a message. A card the payment-service refuses gives `{\"err\": \"...\"}`")
    @ApiResponse(responseCode = "402", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The card was declined")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is empty, or has expired")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is already being completed")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cart is temporarily unavailable, or the booking could not be saved after the payment. Then the payment-service is asked to refund it, and the cart is open again")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The payment could not be confirmed. The cart is open again")
    @PostMapping("/confirm")
    public ResponseEntity<Envelopes.BookingResult> confirm(
            @Valid @RequestBody ReviewConfirmBooking request,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        BookingResponse booking = checkoutService.confirm(userId, request.card());
        return ClientResponse.created(new Envelopes.BookingResult(booking));
    }

    /**
     * Returns an overview of the user's bookings, in three lists of at most 10:
     * upcoming, previous and cancelled. "See more" asks for the next page.
     *
     * @param page   the page, 1 or higher (default 1): 1 gives bookings 1-10 of each list, 2 gives 11-20
     * @param userId the id of the signed-in user, set by the gateway
     * @return a response with the three lists
     */
    @Operation(
            summary = "List my bookings",
            description = """
                    **Access: Customer.**

                    Three lists of at most 10 bookings each: `upcoming` (soonest first), `previous` (most recent first) and \
                    `cancelled` (cancelled as a whole). Page 2 gives the next 10 of each list ("See more").

                    Each booking has the image of its first room type. If the images cannot be fetched, its fields are null.

                    **Response key:** `bookings`.
                    """)
    @ApiResponse(responseCode = "200", description = "The three lists")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid `page`. A `page` that is not a number gives `{\"err\": \"...\"}`")
    @GetMapping("/bookings/me")
    public ResponseEntity<Envelopes.MyBookingsResult> getMyBookings(
            @Parameter(description = "The page, 1 or higher. 1 gives bookings 1–10 of each list, 2 gives 11–20") @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be 1 or higher") int page,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        MyBookingsResponse bookings = bookingService.getMyBookings(userId, page);
        return ClientResponse.ok(new Envelopes.MyBookingsResult(bookings));
    }

    /**
     * Returns one of the user's bookings, with its rooms, extras and what is cancelled.
     *
     * @param bookingId the id of the booking
     * @param userId    the id of the signed-in user, set by the gateway
     * @return a response with the booking
     */
    @Operation(
            summary = "Get one of my bookings",
            description = """
                    **Access: Customer.**

                    The booking with its rooms, extras and what is cancelled.

                    **Response key:** `booking`.
                    """)
    @ApiResponse(responseCode = "200", description = "The booking")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Booking not found. Also when it belongs to someone else")
    @GetMapping("/bookings/me/{bookingId}")
    public ResponseEntity<Envelopes.BookingResult> getMyBooking(
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        BookingResponse booking = bookingService.getMyBooking(userId, bookingId);
        return ClientResponse.ok(new Envelopes.BookingResult(booking));
    }

    /**
     * Returns one room of one of the user's bookings, with its extras, prices,
     * statuses and what its room type and variant include.
     *
     * @param bookingId the id of the booking
     * @param itemId    the id of the booked room
     * @param userId    the id of the signed-in user, set by the gateway
     * @return a response with the booked room
     */
    @Operation(
            summary = "Get one room of my booking",
            description = """
                    **Access: Customer.**

                    The booked room with its stay, status, room type (capacity, beds, primary image, included extras), \
                    variant (included extras), booked extras and prices. `cancelled` is also true when the whole booking is cancelled.

                    Names, prices and dates are as booked. Capacity, beds, image and included extras come from the \
                    inventory-service as they are now; if they cannot be fetched, they are null (the image's fields are null).

                    An included extra's `amount` is null when the amount is not to be shown, e.g. "Wi-Fi" instead of "1 × Wi-Fi".

                    **Response key:** `item`.
                    """)
    @ApiResponse(responseCode = "200", description = "The booked room")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Booking not found, also when it belongs to someone else. Or the booking has no room with this id")
    @GetMapping("/bookings/me/{bookingId}/items/{itemId}")
    public ResponseEntity<Envelopes.BookingItemResult> getMyBookingItem(
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId,
            @Parameter(description = "The id of the booked room") @PathVariable UUID itemId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        BookingItemResponse item = bookingService.getMyBookingItem(userId, bookingId, itemId);
        return ClientResponse.ok(new Envelopes.BookingItemResult(item));
    }

    /**
     * Cancels one of the user's upcoming bookings, with all its rooms and extras.
     *
     * @param bookingId the id of the booking
     * @param userId    the id of the signed-in user, set by the gateway
     * @return a 204 response without a body
     */
    @Operation(
            summary = "Cancel my booking",
            description = """
                    **Access: Customer.**

                    Cancels the whole booking, with all its rooms and extras. Only before the booking starts. \
                    The payment-service decides the refund: in full up to 48 hours before the start, otherwise nothing.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The booking was cancelled")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Booking not found. Also when it belongs to someone else")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is already cancelled, has started, or is being changed right now")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cancellation could not be reported to the payment-service. Nothing was cancelled")
    @PostMapping("/bookings/me/{bookingId}/cancel")
    public ResponseEntity<Void> cancelMyBooking(
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        cancellationService.cancelMyBooking(userId, bookingId);
        return ClientResponse.noContent();
    }

    /**
     * Cancels one room of the user's upcoming booking, with the extras on it.
     * Cancelling the last active room cancels the whole booking.
     *
     * @param bookingId the id of the booking
     * @param itemId    the id of the room
     * @param userId    the id of the signed-in user, set by the gateway
     * @return a 204 response without a body
     */
    @Operation(
            summary = "Cancel one room of my booking",
            description = """
                    **Access: Customer.**

                    Cancels one room and the extras on it. The rest of the booking stays active. Only before the booking starts. \
                    Cancelling the last active room cancels the whole booking.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The room was cancelled")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Room not found: the booking, or the room in it. Also when the booking belongs to someone else")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is cancelled or has started, the room is already cancelled, or the booking is being changed right now")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cancellation could not be reported to the payment-service. Nothing was cancelled")
    @PostMapping("/bookings/me/{bookingId}/items/{itemId}/cancel")
    public ResponseEntity<Void> cancelMyRoom(
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId,
            @Parameter(description = "The id of the booked room (`items[].itemId`)") @PathVariable UUID itemId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        cancellationService.cancelMyRoom(userId, bookingId, itemId);
        return ClientResponse.noContent();
    }

    /**
     * Cancels one extra on a room of the user's upcoming booking. The room and
     * its other extras are not affected.
     *
     * @param bookingId the id of the booking
     * @param itemId    the id of the room
     * @param extraId   the inventory id of the extra on the room
     * @param userId    the id of the signed-in user, set by the gateway
     * @return a 204 response without a body
     */
    @Operation(
            summary = "Cancel one extra on a room of my booking",
            description = """
                    **Access: Customer.**

                    Cancels one extra on one room. The room and its other extras are not affected. Only before the booking starts.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The extra was cancelled")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Extra not found: the booking, the room or the extra")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is cancelled or has started, the room or the extra is already cancelled, or the booking is being changed right now")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cancellation could not be reported to the payment-service. Nothing was cancelled")
    @PostMapping("/bookings/me/{bookingId}/items/{itemId}/extras/{extraId}/cancel")
    public ResponseEntity<Void> cancelMyExtra(
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId,
            @Parameter(description = "The id of the booked room (`items[].itemId`)") @PathVariable UUID itemId,
            @Parameter(description = "The id of the extra on the room (`items[].extras[].extraId`)") @PathVariable UUID extraId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID userId
    ){
        cancellationService.cancelMyExtra(userId, bookingId, itemId, extraId);
        return ClientResponse.noContent();
    }
}
