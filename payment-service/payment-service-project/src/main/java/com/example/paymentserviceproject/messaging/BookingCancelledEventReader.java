package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.exception.InvalidEventException;
import org.springframework.stereotype.Component;

/**
 * Reads {@code payment-booking-cancelled} events.
 */
@Component
public class BookingCancelledEventReader {

    private final EventParser eventParser;

    /**
     * @param eventParser turns event JSON into checked records
     */
    public BookingCancelledEventReader(EventParser eventParser){
        this.eventParser = eventParser;
    }

    /**
     * @param bookingCancelledJson the event's JSON text
     * @return the event, with every field present and valid
     * @throws InvalidEventException if the JSON cannot be read, or a field is missing or invalid
     */
    public BookingCancelledEvent readBookingCancelled(String bookingCancelledJson){
        return eventParser.parseCheckedEvent(bookingCancelledJson, BookingCancelledEvent.class);
    }
}
