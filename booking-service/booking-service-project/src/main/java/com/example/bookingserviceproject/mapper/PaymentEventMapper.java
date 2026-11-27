package com.example.bookingserviceproject.mapper;

import com.example.bookingserviceproject.dto.event.BookingCancelledPaymentEvent;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.CancelledBooking;
import org.springframework.stereotype.Component;

/**
 * Builds the payment event for a booking cancelled as a whole. The room and
 * extra events are still built in {@code CancellationService}.
 */
@Component
public class PaymentEventMapper {

    /**
     * Builds the event for a booking cancelled as a whole. The time and the
     * refund deadline flag come from the stored cancellation, so the event and
     * the database always agree.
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
}
