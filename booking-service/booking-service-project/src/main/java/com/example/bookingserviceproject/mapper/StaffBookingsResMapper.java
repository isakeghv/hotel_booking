package com.example.bookingserviceproject.mapper;

import com.example.bookingserviceproject.dto.response.StaffBookingOverview;
import com.example.bookingserviceproject.dto.response.UserBookingOverview;
import com.example.bookingserviceproject.dto.response.UserBookingsResponse;
import com.example.bookingserviceproject.dto.user.BasicUserInfo;
import com.example.bookingserviceproject.model.Booking;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Converts bookings into the overviews of the staff's booking lists.
 */
@Component
public class StaffBookingsResMapper {
    private final UserResMapper userResMapper;

    /**
     * Creates the mapper with the mapper it uses for the guest.
     *
     * @param userResMapper mapper from the user-service's user information to the guest
     */
    public StaffBookingsResMapper(UserResMapper userResMapper){
        this.userResMapper = userResMapper;
    }

    /**
     * Builds the overview of one booking.
     *
     * @param booking the booking
     * @param rooms   the number of rooms to show
     * @param user    the user's basic information, or null if the user-service could not be asked
     * @return the overview, with the names and {@code isActive} null if there is no user information
     */
    public StaffBookingOverview toOverview(Booking booking, int rooms, BasicUserInfo user){
        return new StaffBookingOverview(
                booking.getBookingId(),
                userResMapper.toResponse(booking.getUserId(), user),
                rooms,
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getNights());
    }

    /**
     * Builds the overview of one booking in a user's list, without the user,
     * which the list returns once.
     *
     * @param booking the booking
     * @param rooms   the number of rooms to show
     * @return the overview
     */
    public UserBookingOverview toUserOverview(Booking booking, int rooms){
        return new UserBookingOverview(
                booking.getBookingId(),
                rooms,
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getNights(),
                booking.isCancelled());
    }

    /**
     * Builds the list of a user's bookings, with the user once.
     *
     * @param userId   the id of the user, from the request
     * @param user     the user's basic information, or null if the user-service could not be asked
     * @param bookings the bookings, already converted
     * @return the list
     */
    public UserBookingsResponse toUserBookings(UUID userId, BasicUserInfo user, List<UserBookingOverview> bookings){
        return new UserBookingsResponse(userResMapper.toResponse(userId, user), bookings);
    }
}
