package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.exception.InvalidEventException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Set;

/**
 * Turns the JSON text of an event into a checked record. The counterpart of the
 * booking-service's {@code EventSender}, which writes the events as JSON text.
 */
@Component
public class EventReader {

    private static final String UNREADABLE_EVENT = "The event is not valid JSON for its type";
    private static final String MISSING_EVENT = "The event has no content";
    private static final String INVALID_FIELDS = "The event has missing or invalid fields: ";

    private final JsonMapper jsonMapper;
    private final Validator validator;

    /**
     * @param jsonMapper reads the JSON text
     * @param validator  checks the record's fields
     */
    public EventReader(JsonMapper jsonMapper, Validator validator){
        this.jsonMapper = jsonMapper;
        this.validator = validator;
    }

    /**
     * Reads a {@code payment-booking-cancelled} event.
     *
     * @param bookingCancelledJson the event's JSON text
     * @return the event, with every field present and valid
     * @throws InvalidEventException if the JSON cannot be read, or a field is missing or invalid
     */
    public BookingCancelledEvent readBookingCancelled(String bookingCancelledJson){
        if (bookingCancelledJson == null) throw new InvalidEventException(MISSING_EVENT);
        BookingCancelledEvent bookingCancelledEvent;
        try {
            bookingCancelledEvent = jsonMapper.readValue(bookingCancelledJson, BookingCancelledEvent.class);
        } catch (JacksonException ex){
            // The cause is kept for the logs. It may quote the bad value, which is safe here:
            // the event holds only ids, an amount and times, never card data
            throw new InvalidEventException(UNREADABLE_EVENT, ex);
        }
        // The JSON text "null" reads as no record at all
        if (bookingCancelledEvent == null) throw new InvalidEventException(MISSING_EVENT);
        Set<ConstraintViolation<BookingCancelledEvent>> fieldViolations = validator.validate(bookingCancelledEvent);
        if (!fieldViolations.isEmpty()){
            List<String> invalidFieldNames = invalidFieldNamesOf(fieldViolations);
            throw new InvalidEventException(INVALID_FIELDS + invalidFieldNames);
        }
        return bookingCancelledEvent;
    }

    // Only the field names: never the values
    private static List<String> invalidFieldNamesOf(Set<ConstraintViolation<BookingCancelledEvent>> fieldViolations){
        return fieldViolations.stream()
                .map(fieldViolation -> fieldViolation.getPropertyPath().toString())
                .sorted()
                .toList();
    }
}
