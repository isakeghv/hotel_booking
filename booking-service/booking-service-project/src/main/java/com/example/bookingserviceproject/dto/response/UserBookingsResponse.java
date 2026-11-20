package com.example.bookingserviceproject.dto.response;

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
        UserResponse user,
        List<UserBookingOverview> bookings
) {}
