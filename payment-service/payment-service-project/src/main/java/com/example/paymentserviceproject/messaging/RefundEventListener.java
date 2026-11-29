package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.service.RefundService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Receives the refund events from the booking-service. Only reads each event
 * and hands it to the service: no logic. An exception makes Kafka retry the
 * event (see {@link KafkaErrorConfig}).
 */
@Component
public class RefundEventListener {

    private static final String PAYMENT_BOOKING_CANCELLED = "payment-booking-cancelled";

    private final EventReader eventReader;
    private final RefundService refundService;

    /**
     * @param eventReader   reads the events' JSON text
     * @param refundService refunds cancelled bookings
     */
    public RefundEventListener(EventReader eventReader, RefundService refundService){
        this.eventReader = eventReader;
        this.refundService = refundService;
    }

    /**
     * A whole booking was cancelled.
     *
     * @param bookingCancelledJson the event's JSON text; the record's key is the bookingId
     */
    @KafkaListener(topics = PAYMENT_BOOKING_CANCELLED)
    public void onBookingCancelled(String bookingCancelledJson){
        BookingCancelledEvent bookingCancelledEvent = eventReader.readBookingCancelled(bookingCancelledJson);
        refundService.refundCancelledBooking(bookingCancelledEvent);
    }
}
