package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.exception.InvalidEventException;
import org.springframework.stereotype.Component;

/**
 * Reads {@code payment-addon-cancelled} events.
 */
@Component
public class AddonCancelledEventReader {

    private final EventParser eventParser;

    /**
     * @param eventParser turns event JSON into checked records
     */
    public AddonCancelledEventReader(EventParser eventParser){
        this.eventParser = eventParser;
    }

    /**
     * @param addonCancelledJson the event's JSON text
     * @return the event, with every field present and valid
     * @throws InvalidEventException if the JSON cannot be read, or a field is missing or invalid
     */
    public AddonCancelledEvent readAddonCancelled(String addonCancelledJson){
        return eventParser.parseCheckedEvent(addonCancelledJson, AddonCancelledEvent.class);
    }
}
