package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.exception.InvalidEventException;
import org.springframework.stereotype.Component;

/**
 * Reads {@code payment-booking-save-failed} events.
 */
@Component
public class BookingSaveFailedEventReader {

    private final EventParser eventParser;

    /**
     * @param eventParser turns event JSON into checked records
     */
    public BookingSaveFailedEventReader(EventParser eventParser){
        this.eventParser = eventParser;
    }

    /**
     * @param bookingSaveFailedJson the event's JSON text
     * @return the event, with every field present
     * @throws InvalidEventException if the JSON cannot be read, or a field is missing
     */
    public BookingSaveFailedEvent readBookingSaveFailed(String bookingSaveFailedJson){
        return eventParser.parseCheckedEvent(bookingSaveFailedJson, BookingSaveFailedEvent.class);
    }
}
