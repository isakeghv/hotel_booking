package com.example.paymentserviceproject.messaging;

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
 * Shared by the event readers, one per event type.
 */
@Component
public class EventParser {

    private static final String UNREADABLE_EVENT = "The event is not valid JSON for its type";
    private static final String MISSING_EVENT = "The event has no content";
    private static final String INVALID_FIELDS = "The event has missing or invalid fields: ";

    private final JsonMapper jsonMapper;
    private final Validator validator;

    /**
     * @param jsonMapper reads the JSON text
     * @param validator  checks the record's fields
     */
    public EventParser(JsonMapper jsonMapper, Validator validator){
        this.jsonMapper = jsonMapper;
        this.validator = validator;
    }

    /**
     * @param eventJson the event's JSON text
     * @param eventType the record to read it into, with Bean Validation on its fields
     * @param <T>       the event's type
     * @return the event, with every field present and valid
     * @throws InvalidEventException if the text cannot be read, or a field is missing or invalid
     */
    public <T> T parseCheckedEvent(String eventJson, Class<T> eventType){
        if (eventJson == null) throw new InvalidEventException(MISSING_EVENT);
        T parsedEvent;
        try {
            parsedEvent = jsonMapper.readValue(eventJson, eventType);
        } catch (JacksonException ex){
            // The cause is kept in the dead-letter record's headers. It may quote the bad value, which is safe here:
            // the events hold only ids, amounts and times, never card data
            throw new InvalidEventException(UNREADABLE_EVENT, ex);
        }
        // The JSON text "null" reads as no record at all
        if (parsedEvent == null) throw new InvalidEventException(MISSING_EVENT);
        Set<ConstraintViolation<T>> fieldViolations = validator.validate(parsedEvent);
        if (!fieldViolations.isEmpty()){
            List<String> invalidFieldNames = invalidFieldNamesOf(fieldViolations);
            throw new InvalidEventException(INVALID_FIELDS + invalidFieldNames);
        }
        return parsedEvent;
    }

    // Only the field names: never the values
    private static List<String> invalidFieldNamesOf(Set<? extends ConstraintViolation<?>> fieldViolations){
        return fieldViolations.stream()
                .map(fieldViolation -> fieldViolation.getPropertyPath().toString())
                .sorted()
                .toList();
    }
}
