package com.example.bookingserviceproject.messaging;

import com.example.bookingserviceproject.dto.event.BookingCancelledEvent;
import com.example.bookingserviceproject.dto.event.ReservationCancelledEvent;
import com.example.bookingserviceproject.dto.event.ReservationConfirmedEvent;
import com.example.bookingserviceproject.dto.event.ReservationItemRemoveEvent;
import com.example.bookingserviceproject.exception.EventPublishException;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import io.github.springwolf.core.asyncapi.annotations.AsyncPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Sends the events the inventory-service listens to. Cart events are keyed by
 * the user, so all events for one user's cart go to the same partition.
 * Booking events are keyed by the booking.
 */
@Component
public class InventoryEventPublisher {
    private static final String RESERVATION_ITEM_REMOVE = "reservation-item-remove";
    private static final String RESERVATION_CANCELLED = "reservation-cancelled";
    private static final String RESERVATION_CONFIRMED = "reservation-confirmed";
    private static final String BOOKING_CANCELLED = "booking-cancelled";

    private final EventSender eventSender;

    /**
     * Creates the publisher with the sender it uses.
     *
     * @param eventSender sends events to Kafka as JSON
     */
    public InventoryEventPublisher(EventSender eventSender){
        this.eventSender = eventSender;
    }

    /**
     * Tells inventory that the user removed a room from the cart, so it releases the room.
     * Waits until Kafka has stored the event.
     *
     * @param userId the id of the user
     * @param itemId the id of the removed room in the cart
     * @throws EventPublishException if the event could not be sent
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = RESERVATION_ITEM_REMOVE,
            description = """
                    For the inventory-service. Sent when a user removes one room from their cart before paying, so inventory releases it.

                    - Waits until Kafka has stored the event, and only then removes the room from the cart. If it cannot be sent, \
                    the user gets 503 and the room stays in the cart, so the two carts stay the same.""",
            payloadType = ReservationItemRemoveEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")))
    public void reservationItemRemove(UUID userId, UUID itemId){
        eventSender.sendAndWait(RESERVATION_ITEM_REMOVE, userId.toString(), new ReservationItemRemoveEvent(userId, itemId));
    }

    /**
     * Tells inventory that the user emptied the cart, so it releases all rooms.
     * Does not wait for Kafka, and never throws: a failure is only logged, and
     * inventory releases the rooms itself when its cart expires.
     *
     * @param userId the id of the user
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = RESERVATION_CANCELLED,
            description = """
                    For the inventory-service. Sent when a user empties their cart before paying, so inventory releases all its rooms.

                    - Sent after the cart is deleted, without waiting for Kafka to store it. A failure is only logged: inventory releases the rooms \
                    itself when its cart expires.""",
            payloadType = ReservationCancelledEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")))
    public void reservationCancelled(UUID userId){
        eventSender.sendWithoutWaiting(RESERVATION_CANCELLED, userId.toString(), new ReservationCancelledEvent(userId));
    }

    /**
     * Tells inventory that the user's booking is paid and saved, so it stores
     * the rooms in its cart as booked. Waits until Kafka has stored the event.
     *
     * @param userId the id of the user
     * @throws EventPublishException if the event could not be sent
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = RESERVATION_CONFIRMED,
            description = """
                    For the inventory-service. Sent when a booking is paid and saved, so inventory stores the rooms in the user's cart as booked.

                    - Sent after the booking is saved, waiting for Kafka (about 5 s). If it cannot be sent, an error is logged with the \
                    booking, the user and the item ids, and the booking still succeeds: it is paid and saved. Inventory's cart then \
                    expires and releases the rooms, so they must be stored as booked by hand.""",
            payloadType = ReservationConfirmedEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")))
    public void reservationConfirmed(UUID userId){
        eventSender.sendAndWait(RESERVATION_CONFIRMED, userId.toString(), new ReservationConfirmedEvent(userId));
    }

    /**
     * Tells inventory that a paid booking was cancelled, so it frees the rooms.
     * Does not wait for Kafka, and never throws: a failure is only logged, and
     * the rooms stay blocked until it is fixed.
     *
     * @param bookingId the cancelled booking
     * @param itemIds   the ids of the booking's rooms
     */
    @AsyncPublisher(operation = @AsyncOperation(
            channelName = BOOKING_CANCELLED,
            description = """
                    For the inventory-service. Sent when rooms of a paid booking are cancelled, so inventory frees them: all rooms \
                    when the whole booking is cancelled (by the customer or staff), or one room when a customer cancels only that room.

                    - Sent after the cancellation is committed, without waiting for Kafka to store it. A failure is only logged: the rooms stay \
                    blocked in inventory until it is fixed.""",
            payloadType = BookingCancelledEvent.class))
    @KafkaAsyncOperationBinding(messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = "The booking id", example = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40")))
    public void bookingCancelled(UUID bookingId, List<UUID> itemIds){
        eventSender.sendWithoutWaiting(BOOKING_CANCELLED, bookingId.toString(), new BookingCancelledEvent(itemIds));
    }
}
