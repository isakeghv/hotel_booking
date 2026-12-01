package com.example.bookingserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * One page of a user's bookings, for staff. Returned as the response body
 * itself: unlike the other bodies (see {@link Envelopes}), it has two keys, so
 * the user is returned once instead of in every booking.
 *
 * @param user     the user. Always present
 * @param bookings the user's bookings, latest start first. Empty if there are none
 */
public record UserBookingsResponse(
        @Schema(description = "The user")
        UserResponse user,
        @Schema(description = "The user's bookings, latest start first. Empty if there are none")
        List<UserBookingOverview> bookings
) {}
