package com.example.bookingserviceproject.messaging;

import com.example.bookingserviceproject.dto.event.BookingConfirmedNotification;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import io.github.springwolf.core.asyncapi.annotations.AsyncPublisher;
import org.springframework.stereotype.Component;

/**
 * Sends the events the notification-service listens to.
 */
@Component
public class NotificationEventPublisher {
    private static final String BOOKING_CONFIRMED = "booking-confirmed";

    private final EventSender eventSender;

    /**
     * Creates the publisher with the sender it uses.
     *
     * @param eventSender sends events to Kafka as JSON
     */
    public NotificationEventPublisher(EventSender eventSender){
        this.eventSender = eventSender;
    }

    /**
     * Tells the notification-service that a booking is paid and saved, so it
     * sends the confirmation email. Does not wait for Kafka, and never throws:
     * the email must never undo a booking, so a failure is only logged.
     *
     * @param notification what the email needs
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = BOOKING_CONFIRMED,
            description = """
                    For the notification-service. Sent when a booking is paid and saved, so the guest gets a confirmation email.

                    - Sent last, without waiting for Kafka to store it. A failure is only logged: the email must never undo a booking.""",
            payloadType = BookingConfirmedNotification.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")))
    public void bookingConfirmed(BookingConfirmedNotification notification){
        eventSender.sendWithoutWaiting(BOOKING_CONFIRMED, notification.userId().toString(), notification);
    }
}
