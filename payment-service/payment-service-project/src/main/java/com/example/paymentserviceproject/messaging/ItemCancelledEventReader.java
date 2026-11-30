package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.exception.InvalidEventException;
import org.springframework.stereotype.Component;

/**
 * Reads {@code payment-item-cancelled} events.
 */
@Component
public class ItemCancelledEventReader {

    private final EventParser eventParser;

    /**
     * @param eventParser turns event JSON into checked records
     */
    public ItemCancelledEventReader(EventParser eventParser){
        this.eventParser = eventParser;
    }

    /**
     * @param itemCancelledJson the event's JSON text
     * @return the event, with every field present and valid
     * @throws InvalidEventException if the JSON cannot be read, or a field is missing or invalid
     */
    public ItemCancelledEvent readItemCancelled(String itemCancelledJson){
        return eventParser.parseCheckedEvent(itemCancelledJson, ItemCancelledEvent.class);
    }
}
