package com.example.notificationserviceproject.messaging;

import com.example.notificationserviceproject.dto.event.BookingConfirmedEvent;
import com.example.notificationserviceproject.service.BookingConfirmationService;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncListener;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Consumes {@code booking-confirmed} events from the booking-service.
 *
 * <p>The listener is documented for Springwolf with {@link AsyncListener},
 * shown at /notification/springwolf/asyncapi-ui.html. It takes a raw
 * String, so the payload type is given there explicitly.
 */
@Component
public class BookingConfirmedListener {

    private static final String TOPIC = "booking-confirmed";

    // For the documentation only: must match spring.kafka.consumer.group-id in application.properties
    private static final String NOTIFICATION_GROUP = "notification-group";
    private static final String USER_ID_KEY_DESCRIPTION = "The guest's user id";
    private static final String USER_ID_KEY_EXAMPLE = "3fa85f64-5717-4562-b3fc-2c963f66afa6";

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
     * @param payload the event as a JSON string; the record's key is the userId
     */
    @AsyncListener(operation = @AsyncOperation(
            channelName = TOPIC,
            description = """
                    Sent by the booking-service after a booking is paid and saved. Builds the booking confirmation \
                    email and hands it to a simulated email provider: no email is actually sent.

                    - The guest's name and email address are fetched from the user-service.
                    - Stored in `emails` with all of its text: `ACCEPTED`, or `FAILED` with the reason when the \
                    contact info could not be fetched or the email was not accepted.
                    - Safe to receive twice: ignored when the booking already has an accepted confirmation email. \
                    After a failed attempt it is tried again.
                    - The email shows no booking id, room numbers or other ids.""",
            payloadType = BookingConfirmedEvent.class))
    @KafkaAsyncOperationBinding(groupId = NOTIFICATION_GROUP,
            messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = USER_ID_KEY_DESCRIPTION, example = USER_ID_KEY_EXAMPLE)))
    @KafkaListener(topics = TOPIC)
    public void onBookingConfirmed(String payload) {
        BookingConfirmedEvent event = jsonMapper.readValue(payload, BookingConfirmedEvent.class);
        bookingConfirmationService.sendConfirmation(event);
    }
}
