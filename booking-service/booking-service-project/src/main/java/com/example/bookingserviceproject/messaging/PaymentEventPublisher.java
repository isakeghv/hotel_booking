package com.example.bookingserviceproject.messaging;

import com.example.bookingserviceproject.dto.event.AddonCancelledPaymentEvent;
import com.example.bookingserviceproject.dto.event.BookingCancelledPaymentEvent;
import com.example.bookingserviceproject.dto.event.BookingSaveFailedPaymentEvent;
import com.example.bookingserviceproject.dto.event.ItemCancelledPaymentEvent;
import com.example.bookingserviceproject.exception.EventPublishException;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import io.github.springwolf.core.asyncapi.annotations.AsyncPublisher;
import org.springframework.stereotype.Component;

/**
 * Sends the events the payment-service listens to. Events are keyed by the
 * booking, so all events for one booking go to the same partition.
 */
@Component
public class PaymentEventPublisher {
    private static final String PAYMENT_BOOKING_CANCELLED = "payment-booking-cancelled";
    private static final String PAYMENT_ITEM_CANCELLED = "payment-item-cancelled";
    private static final String PAYMENT_ADDON_CANCELLED = "payment-addon-cancelled";
    private static final String PAYMENT_BOOKING_SAVE_FAILED = "payment-booking-save-failed";

    private final EventSender eventSender;

    /**
     * Creates the publisher with the sender it uses.
     *
     * @param eventSender sends events to Kafka as JSON
     */
    public PaymentEventPublisher(EventSender eventSender){
        this.eventSender = eventSender;
    }

    /**
     * Tells the payment-service that a booking was cancelled, so it decides
     * whether to refund it. Waits until Kafka has stored the event: a
     * cancellation must never become final without the payment-service being told.
     *
     * @param event the cancellation
     * @throws EventPublishException if the event could not be sent
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = PAYMENT_BOOKING_CANCELLED,
            description = """
                    For the payment-service. Sent when a paid booking is cancelled as a whole, by the customer or staff, so the \
                    payment-service decides whether to refund it (in full up to 48 hours before the start, or always with \
                    `ignoreRefundDeadline`).

                    - Sent before the cancellation is committed, waiting for Kafka. If it cannot be sent, nothing is cancelled and the \
                    caller gets 503, so the payment-service is told about every cancellation.""",
            payloadType = BookingCancelledPaymentEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The booking id", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40")))
    public void bookingCancelled(BookingCancelledPaymentEvent event){
        eventSender.sendAndWait(PAYMENT_BOOKING_CANCELLED, event.bookingId().toString(), event);
    }

    /**
     * Tells the payment-service that one room (with its extras) was cancelled,
     * so it decides whether to refund it. Waits until Kafka has stored the event:
     * a cancellation must never become final without the payment-service being told.
     *
     * @param event the cancellation
     * @throws EventPublishException if the event could not be sent
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = PAYMENT_ITEM_CANCELLED,
            description = """
                    For the payment-service. Sent when a customer cancels one room of a paid booking, with its extras, so the \
                    payment-service decides whether to refund it. Also for the last active room, which cancels the whole \
                    booking: then no payment-booking-cancelled is sent, as this event already covers what is left.

                    - Sent before the cancellation is committed, waiting for Kafka. If it cannot be sent, nothing is cancelled and the \
                    caller gets 503, so the payment-service is told about every cancellation.""",
            payloadType = ItemCancelledPaymentEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The booking id", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40")))
    public void itemCancelled(ItemCancelledPaymentEvent event){
        eventSender.sendAndWait(PAYMENT_ITEM_CANCELLED, event.bookingId().toString(), event);
    }

    /**
     * Tells the payment-service that one extra on a room was cancelled, so it
     * decides whether to refund it. Waits until Kafka has stored the event: a
     * cancellation must never become final without the payment-service being told.
     *
     * @param event the cancellation
     * @throws EventPublishException if the event could not be sent
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = PAYMENT_ADDON_CANCELLED,
            description = """
                    For the payment-service. Sent when a customer cancels one extra on a room of a paid booking, so the payment-service \
                    decides whether to refund it.

                    - Sent before the cancellation is committed, waiting for Kafka. If it cannot be sent, nothing is cancelled and the \
                    caller gets 503, so the payment-service is told about every cancellation.""",
            payloadType = AddonCancelledPaymentEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The booking id", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40")))
    public void addonCancelled(AddonCancelledPaymentEvent event){
        eventSender.sendAndWait(PAYMENT_ADDON_CANCELLED, event.bookingId().toString(), event);
    }

    /**
     * Tells the payment-service that a booking was paid but could not be saved,
     * so it refunds it in full. Waits until Kafka has stored the event, so a
     * failure can be logged for a refund by hand.
     *
     * @param event the failed save
     * @throws EventPublishException if the event could not be sent
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = PAYMENT_BOOKING_SAVE_FAILED,
            description = """
                    For the payment-service. Sent when confirm charged the guest, but saving the booking to the database failed, so the \
                    payment-service refunds it in full.

                    - Waits for Kafka. If it cannot be sent, an error is logged with the booking, the user, the payment id and the amount, \
                    so it can be refunded by hand. The guest gets 500 either way, and the cart is opened again afterwards, whether or not the event was sent.""",
            payloadType = BookingSaveFailedPaymentEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The booking id", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40")))
    public void bookingSaveFailed(BookingSaveFailedPaymentEvent event){
        eventSender.sendAndWait(PAYMENT_BOOKING_SAVE_FAILED, event.bookingId().toString(), event);
    }
}
