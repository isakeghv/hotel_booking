package com.example.bookingserviceproject.mapper;

import com.example.bookingserviceproject.dto.event.AddonCancelledPaymentEvent;
import com.example.bookingserviceproject.dto.event.BookingCancelledPaymentEvent;
import com.example.bookingserviceproject.dto.event.ItemCancelledPaymentEvent;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.CancelledAddon;
import com.example.bookingserviceproject.model.CancelledBooking;
import com.example.bookingserviceproject.model.CancelledItem;
import org.springframework.stereotype.Component;

/**
 * Converts cancellations into the events the payment-service listens to. The
 * time comes from the stored cancellation, so the event and the database
 * always agree. The user is always the customer who booked, also when staff
 * cancelled: the refund goes to them.
 */
@Component
public class PaymentEventMapper {
    // Only customers can cancel single rooms and extras, and they never skip the refund deadline.
    // cancelled_items / cancelled_addons have no column for it (booking_notes.md, items 17 and 23)
    private static final boolean CUSTOMER_REFUND_DEADLINE_IGNORED = false;

    /**
     * Builds the event for a booking cancelled as a whole. The refund deadline
     * flag comes from the stored cancellation too.
     *
     * @param cancellation the booking's cancellation
     * @param amount       what is still active: the rooms and extras not cancelled on their own earlier
     * @return the event. Its user is the customer who booked, also when staff cancelled
     */
    public BookingCancelledPaymentEvent toBookingCancelled(CancelledBooking cancellation, int amount){
        Booking booking = cancellation.getBooking();
        return new BookingCancelledPaymentEvent(
                booking.getBookingId(),
                booking.getUserId(),
                amount,
                booking.getStartTime(),
                cancellation.getCancelledAt(),
                cancellation.isRefundDeadlineIgnored());
    }

    /**
     * Builds the event for one room cancelled on its own. It covers the room and its extras.
     *
     * @param cancellation the room's cancellation
     * @param amount       the room's price plus its extras that were still active
     * @return the event
     */
    public ItemCancelledPaymentEvent toItemCancelled(CancelledItem cancellation, int amount){
        Booking booking = cancellation.getBooking();
        return new ItemCancelledPaymentEvent(
                booking.getBookingId(),
                cancellation.getItem().getItemId(),
                booking.getUserId(),
                amount,
                booking.getStartTime(),
                cancellation.getCancelledAt(),
                CUSTOMER_REFUND_DEADLINE_IGNORED);
    }

    /**
     * Builds the event for one extra cancelled on its own. The amount is the extra's
     * price, so unlike the room and booking events it needs no {@code amount} argument.
     *
     * @param cancellation the extra's cancellation
     * @return the event
     */
    public AddonCancelledPaymentEvent toAddonCancelled(CancelledAddon cancellation){
        Booking booking = cancellation.getBooking();
        return new AddonCancelledPaymentEvent(
                booking.getBookingId(),
                cancellation.getAddon().getAddonId(),
                booking.getUserId(),
                cancellation.getAddon().getPrice(),
                booking.getStartTime(),
                cancellation.getCancelledAt(),
                CUSTOMER_REFUND_DEADLINE_IGNORED);
    }
}
