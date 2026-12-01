package com.example.notificationserviceproject.messaging;

import com.example.notificationserviceproject.dto.event.BookingConfirmedEvent;
import com.example.notificationserviceproject.service.BookingConfirmationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Consumes {@code booking-confirmed} events from the booking-service.
 */
@Component
public class BookingConfirmedListener {

    private static final String TOPIC = "booking-confirmed";

    private final JsonMapper jsonMapper;
    private final BookingConfirmationService bookingConfirmationService;

    /**
     * Creates the listener.
     *
     * @param jsonMapper                 reads the event's JSON
     * @param bookingConfirmationService sends the confirmation email
     */
    public BookingConfirmedListener(JsonMapper jsonMapper, BookingConfirmationService bookingConfirmationService) {
        this.jsonMapper = jsonMapper;
        this.bookingConfirmationService = bookingConfirmationService;
    }

    /**
     * Reads the event and hands it to the service. Unreadable JSON or an unexpected error propagates to Kafka's
     * default error handler.
     *
     * @param payload the event as a JSON string
     */
    @KafkaListener(topics = TOPIC)
    public void onBookingConfirmed(String payload) {
        BookingConfirmedEvent event = jsonMapper.readValue(payload, BookingConfirmedEvent.class);
        bookingConfirmationService.sendConfirmation(event);
    }
}
