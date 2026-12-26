package com.example.bookingserviceproject.controller;

import com.example.bookingserviceproject.dto.response.Envelopes;
import com.example.bookingserviceproject.dto.response.StaffBookingOverview;
import com.example.bookingserviceproject.dto.response.StaffBookingResponse;
import com.example.bookingserviceproject.dto.response.UserBookingsResponse;
import com.example.bookingserviceproject.service.CancellationService;
import com.example.bookingserviceproject.service.StaffBookingService;
import com.example.bookingserviceproject.utils.ClientResponse;
import com.example.bookingserviceproject.utils.RefundUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for the staff's views of bookings, and cancelling a
 * user's booking. Only staff (level 1-3) get here: access is checked by the gateway.
 */
@Tag(name = "Staff bookings")
@RestController
@RequestMapping("/api/booking")
public class StaffBookingController {
    private final StaffBookingService staffBookingService;
    private final CancellationService cancellationService;

    /**
     * Creates the controller with the services it delegates to.
     *
     * @param staffBookingService service for the staff's views of bookings
     * @param cancellationService service that cancels bookings
     */
    public StaffBookingController(StaffBookingService staffBookingService, CancellationService cancellationService){
        this.staffBookingService = staffBookingService;
        this.cancellationService = cancellationService;
    }

    /**
     * Returns an overview of the bookings that start, end, or are ongoing on a
     * date, 20 at a time, earliest start first. "See more" asks for the next page.
     *
     * @param date      the date, ISO {@code YYYY-MM-DD}, without a time
     * @param page      the page, 1 or higher (default 1): 1 gives bookings 1-20, 2 gives 21-40
     * @param cancelled true for only bookings cancelled as a whole, false (default) for only live bookings
     * @return a response with the bookings
     */
    @Operation(
            summary = "List bookings on a date",
            description = """
                    **Access: Staff.**

                    The bookings that start, end, or are ongoing on the date, 20 at a time, earliest start first. \
                    Page 2 gives the next 20 ("See more"). `cancelled=true` lists only bookings cancelled as a whole.

                    The guest's name comes from the user-service. If it cannot be asked, the names are null.

                    **Response key:** `bookings`.
                    """)
    @ApiResponse(responseCode = "200", description = "The bookings. Empty if there are none")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid `page`. A missing or invalid `date`, or a `cancelled` other than `true`/`false`, gives `{\"err\": \"...\"}`")
    @GetMapping("/bookings")
    public ResponseEntity<Envelopes.StaffBookingsResult> getBookingsOn(
            @Parameter(description = "The date, `YYYY-MM-DD`", example = "2026-11-17") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "The page, 1 or higher. 1 gives bookings 1–20, 2 gives 21–40") @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be 1 or higher") int page,
            @Parameter(description = "`true` for only bookings cancelled as a whole, `false` for only live bookings") @RequestParam(defaultValue = "false") boolean cancelled
    ){
        List<StaffBookingOverview> bookings = staffBookingService.getBookingsOn(date, page, cancelled);
        return ClientResponse.ok(new Envelopes.StaffBookingsResult(bookings));
    }

    /**
     * Returns one of a user's bookings, with every room (room number, variant
     * and what it includes, check-in/out), the extras, prices, cancellations,
     * and the guest.
     *
     * @param userId    the id of the user who owns the booking
     * @param bookingId the id of the booking
     * @return a response with the booking
     */
    @Operation(
            summary = "Get one of a user's bookings",
            description = """
                    **Access: Staff.**

                    The booking with every room (room number, variant and what it includes, checked in or out), its extras, \
                    prices, cancellations (who and when) and the guest. If inventory or the user-service cannot be asked, \
                    the parts from them are empty or null, never an error.

                    The booking must belong to the user in the path, so another customer's booking is never opened by \
                    mistake. A booking of another user gives the same 404 as one that does not exist.

                    **Response key:** `booking`.
                    """)
    @ApiResponse(responseCode = "200", description = "The booking")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The user has no booking with this id: `The requested booking cannot be found`")
    @GetMapping("/users/{userId}/bookings/{bookingId}")
    public ResponseEntity<Envelopes.StaffBookingResult> getBooking(
            @Parameter(description = "The id of the user who owns the booking") @PathVariable UUID userId,
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId
    ){
        StaffBookingResponse booking = staffBookingService.getBooking(userId, bookingId);
        return ClientResponse.ok(new Envelopes.StaffBookingResult(booking));
    }

    /**
     * Returns an overview of all of a user's bookings, live and cancelled, in
     * one list, 20 at a time, latest start first, with the user once. "See
     * more" asks for the next page.
     *
     * @param userId the id of the user
     * @param page   the page, 1 or higher (default 1): 1 gives bookings 1-20, 2 gives 21-40
     * @return a response with the user and the bookings
     */
    @Operation(
            summary = "List a user's bookings",
            description = """
                    **Access: Staff.**

                    All of the user's bookings, live and cancelled, in one list, 20 at a time, latest start first. \
                    Page 2 gives the next 20 ("See more"). The user is returned once, not in every booking.

                    **Response keys:** `user` and `bookings`.
                    """)
    @ApiResponse(responseCode = "200", description = "The user and their bookings. `bookings` is empty if there are none")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid `page`. An invalid id in the path gives `{\"err\": \"...\"}`")
    @GetMapping("/users/{userId}/bookings")
    public ResponseEntity<UserBookingsResponse> getUserBookings(
            @Parameter(description = "The id of the user") @PathVariable UUID userId,
            @Parameter(description = "The page, 1 or higher. 1 gives bookings 1–20, 2 gives 21–40") @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be 1 or higher") int page
    ){
        return ClientResponse.ok(staffBookingService.getUserBookings(userId, page));
    }

    /**
     * Cancels one of a user's upcoming bookings as a whole, unless a guest has
     * checked in. The payment-service decides the refund for the customer who booked.
     *
     * @param userId               the id of the user who owns the booking
     * @param bookingId            the id of the booking
     * @param ignoreRefundDeadline true to have it refunded regardless of the refund deadline ({@link RefundUtils#REFUND_DEADLINE}). Default false
     * @param staffId              the staff member who cancels, from the gateway
     * @return a 204 response without a body
     */
    @Operation(
            summary = "Cancel one of a user's bookings",
            description = """
                    **Access: Staff.**

                    Cancels an upcoming booking as a whole, unless a guest has checked in to one of its active rooms. \
                    The payment-service decides the refund for the customer who booked: in full up to 48 hours before the start, \
                    or regardless of the deadline with `ignoreRefundDeadline=true`.

                    The booking must belong to the user in the path, so another customer's booking is never cancelled by \
                    mistake. A booking of another user gives the same 404 as one that does not exist.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The booking was cancelled")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An invalid id in the path, or an `ignoreRefundDeadline` other than `true`/`false`")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The user has no booking with this id: `The requested booking cannot be found`")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking is already cancelled, has started, has a guest checked in, or is being changed right now")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The cancellation could not be reported to the payment-service. Nothing was cancelled")
    @PostMapping("/users/{userId}/bookings/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @Parameter(description = "The id of the user who owns the booking") @PathVariable UUID userId,
            @Parameter(description = "The id of the booking") @PathVariable UUID bookingId,
            @Parameter(description = "`true` to have it refunded regardless of the 48-hour deadline. Only exactly `true` or `false`") @RequestParam(defaultValue = "false") boolean ignoreRefundDeadline,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID staffId
    ){
        cancellationService.cancelBookingAsStaff(staffId, userId, bookingId, ignoreRefundDeadline);
        return ClientResponse.noContent();
    }
}
