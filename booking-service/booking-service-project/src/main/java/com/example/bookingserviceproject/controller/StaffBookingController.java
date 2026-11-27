package com.example.bookingserviceproject.controller;

import com.example.bookingserviceproject.dto.response.Envelopes;
import com.example.bookingserviceproject.dto.response.StaffBookingOverview;
import com.example.bookingserviceproject.dto.response.StaffBookingResponse;
import com.example.bookingserviceproject.dto.response.UserBookingsResponse;
import com.example.bookingserviceproject.service.CancellationService;
import com.example.bookingserviceproject.service.StaffBookingService;
import com.example.bookingserviceproject.utils.ClientResponse;
import com.example.bookingserviceproject.utils.RefundUtils;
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
 * REST controller for the staff's views of bookings, and cancelling any
 * booking. Only staff (level 1-3) get here: access is checked by the gateway.
 */
@RestController
@RequestMapping("/booking")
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
    @GetMapping("/bookings")
    public ResponseEntity<Envelopes.StaffBookingsResult> getBookingsOn(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be 1 or higher") int page,
            @RequestParam(defaultValue = "false") boolean cancelled
    ){
        List<StaffBookingOverview> bookings = staffBookingService.getBookingsOn(date, page, cancelled);
        return ClientResponse.ok(new Envelopes.StaffBookingsResult(bookings));
    }

    /**
     * Returns any booking, with every room (room number, variant and what it
     * includes, check-in/out), the extras, prices, cancellations, and the guest.
     *
     * @param bookingId the id of the booking
     * @return a response with the booking
     */
    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<Envelopes.StaffBookingResult> getBooking(@PathVariable UUID bookingId){
        StaffBookingResponse booking = staffBookingService.getBooking(bookingId);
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
    @GetMapping("/users/{userId}/bookings")
    public ResponseEntity<UserBookingsResponse> getUserBookings(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must be 1 or higher") int page
    ){
        return ClientResponse.ok(staffBookingService.getUserBookings(userId, page));
    }

    /**
     * Cancels any upcoming booking as a whole, unless a guest has checked in.
     * The payment-service decides the refund for the customer who booked.
     *
     * @param bookingId            the id of the booking
     * @param ignoreRefundDeadline true to have it refunded regardless of the refund deadline ({@link RefundUtils#REFUND_DEADLINE}). Default false
     * @param staffId              the staff member who cancels, from the gateway
     * @return a 204 response without a body
     */
    @PostMapping("/bookings/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable UUID bookingId,
            @RequestParam(defaultValue = "false") boolean ignoreRefundDeadline,
            @RequestHeader("X-User-Id") UUID staffId
    ){
        cancellationService.cancelBookingAsStaff(staffId, bookingId, ignoreRefundDeadline);
        return ClientResponse.noContent();
    }
}
