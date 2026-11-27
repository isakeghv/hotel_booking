package com.example.bookingserviceproject.utils;

import com.example.bookingserviceproject.exception.ConflictException;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.BookingItem;

import java.time.LocalDateTime;

/**
 * When a booked room can be checked in or out. Only the rules: the
 * registration itself is done by {@code RegistrationService}. Each method
 * checks in order, so only the first broken rule is reported.
 */
public final class RegistrationRules {

    private RegistrationRules(){}

    /**
     * A room can be checked in once, if neither it nor its booking is
     * cancelled, from its check-in time until the start of its check-out day.
     *
     * @param booking the room's booking
     * @param item    the room, with its own cancellation
     * @param now     the current time (local hotel time)
     * @throws ConflictException if any of these does not hold
     */
    public static void checkCanCheckIn(Booking booking, BookingItem item, LocalDateTime now){
        if (booking.isCancelled()) throw new ConflictException("This booking is cancelled");
        if (item.isCancelledOnItsOwn()) throw new ConflictException("This room is cancelled");
        if (item.isCheckedIn()) throw new ConflictException("This room is already checked in");
        if (now.isBefore(item.getFromTime())) throw new ConflictException("It is too early to check in to this room");
        // The last moment to check in is the end of the day before the check-out day
        LocalDateTime checkOutDayStart = item.getToTime().toLocalDate().atStartOfDay();
        if (!now.isBefore(checkOutDayStart)) throw new ConflictException("It is too late to check in to this room");
    }

    /**
     * A room can be checked out once, after it was checked in. No cancellation
     * check: a cancelled room cannot be checked in, so it cannot get here.
     *
     * @param item the room
     * @throws ConflictException if it is not checked in, or already checked out
     */
    public static void checkCanCheckOut(BookingItem item){
        if (!item.isCheckedIn()) throw new ConflictException("This room is not checked in");
        if (item.isCheckedOut()) throw new ConflictException("This room is already checked out");
        // TODO: Known and intended for now: a guest can be checked out at any time, also after the room's
        //  check-out time, at no extra cost. A charge for overstaying (by hours late) is planned for later
        //  (booking_notes.md, item 25)
    }
}
