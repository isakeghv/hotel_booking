package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.service.AddonRefundService;
import com.example.paymentserviceproject.service.ItemRefundService;
import com.example.paymentserviceproject.service.RefundService;
import com.example.paymentserviceproject.service.UnsavedBookingRefundService;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncKey;
import io.github.springwolf.bindings.kafka.annotations.KafkaAsyncOperationBinding.KafkaAsyncMessageBinding;
import io.github.springwolf.core.asyncapi.annotations.AsyncListener;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Receives the refund events from the booking-service. Only reads each event
 * and hands it to its service: no logic. An exception makes Kafka retry the
 * event (see {@link KafkaErrorConfig}).
 *
 * <p>Each listener is documented for Springwolf with {@link AsyncListener},
 * shown at /payment/springwolf/asyncapi-ui.html. The listeners take a raw
 * String, so the payload type is given there explicitly.
 */
@Component
public class RefundEventListener {

    // Package-private: FailedRefundRecoverer records a failed event by its topic
    static final String PAYMENT_BOOKING_CANCELLED = "payment-booking-cancelled";
    static final String PAYMENT_ITEM_CANCELLED = "payment-item-cancelled";
    static final String PAYMENT_ADDON_CANCELLED = "payment-addon-cancelled";
    static final String PAYMENT_BOOKING_SAVE_FAILED = "payment-booking-save-failed";

    // For the documentation only: must match spring.kafka.consumer.group-id in application.properties
    private static final String PAYMENT_SERVICE_GROUP = "payment-service-group";
    private static final String BOOKING_ID_KEY_DESCRIPTION = "The booking id";
    private static final String BOOKING_ID_KEY_EXAMPLE = "9b2d6c1e-4f6a-4c1e-9d3b-2a7e8f1c5d40";

    private final BookingCancelledEventReader bookingCancelledEventReader;
    private final ItemCancelledEventReader itemCancelledEventReader;
    private final AddonCancelledEventReader addonCancelledEventReader;
    private final BookingSaveFailedEventReader bookingSaveFailedEventReader;
    private final RefundService refundService;
    private final ItemRefundService itemRefundService;
    private final AddonRefundService addonRefundService;
    private final UnsavedBookingRefundService unsavedBookingRefundService;

    /**
     * @param bookingCancelledEventReader  reads booking cancellations
     * @param itemCancelledEventReader     reads room cancellations
     * @param addonCancelledEventReader    reads extra cancellations
     * @param bookingSaveFailedEventReader reads failed booking saves
     * @param refundService                refunds cancelled bookings
     * @param itemRefundService            refunds cancelled rooms
     * @param addonRefundService           refunds cancelled extras
     * @param unsavedBookingRefundService  refunds bookings that could not be saved
     */
    public RefundEventListener(BookingCancelledEventReader bookingCancelledEventReader,
                               ItemCancelledEventReader itemCancelledEventReader,
                               AddonCancelledEventReader addonCancelledEventReader,
                               BookingSaveFailedEventReader bookingSaveFailedEventReader, RefundService refundService,
                               ItemRefundService itemRefundService, AddonRefundService addonRefundService,
                               UnsavedBookingRefundService unsavedBookingRefundService){
        this.bookingCancelledEventReader = bookingCancelledEventReader;
        this.itemCancelledEventReader = itemCancelledEventReader;
        this.addonCancelledEventReader = addonCancelledEventReader;
        this.bookingSaveFailedEventReader = bookingSaveFailedEventReader;
        this.refundService = refundService;
        this.itemRefundService = itemRefundService;
        this.addonRefundService = addonRefundService;
        this.unsavedBookingRefundService = unsavedBookingRefundService;
    }

    /**
     * A whole booking was cancelled.
     *
     * @param bookingCancelledJson the event's JSON text; the record's key is the bookingId
     */
    @AsyncListener(operation = @AsyncOperation(
            channelName = PAYMENT_BOOKING_CANCELLED,
            description = """
                    Sent by the booking-service when a paid booking is cancelled as a whole. Refunds the booking's latest \
                    payment if it was cancelled at least 48 hours before the start, or always with `ignoreRefundDeadline` \
                    if the booking had not started.

                    - Refunds at most `amount`, capped at what is left of the payment after earlier refunds.
                    - Stored in `refunds` + `booking_refund`, only when money was refunded.
                    - Safe to receive twice: a booking already refunded from that payment is ignored.
                    - No payment for the booking, too late, or nothing left: nothing is refunded or stored.""",
            payloadType = BookingCancelledEvent.class))
    @KafkaAsyncOperationBinding(groupId = PAYMENT_SERVICE_GROUP,
            messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = BOOKING_ID_KEY_DESCRIPTION, example = BOOKING_ID_KEY_EXAMPLE)))
    @KafkaListener(topics = PAYMENT_BOOKING_CANCELLED)
    public void onBookingCancelled(String bookingCancelledJson){
        BookingCancelledEvent bookingCancelledEvent = bookingCancelledEventReader.readBookingCancelled(bookingCancelledJson);
        refundService.refundCancelledBooking(bookingCancelledEvent);
    }

    /**
     * One room (with its extras) was cancelled.
     *
     * @param itemCancelledJson the event's JSON text; the record's key is the bookingId
     */
    @AsyncListener(operation = @AsyncOperation(
            channelName = PAYMENT_ITEM_CANCELLED,
            description = """
                    Sent by the booking-service when one room of a paid booking is cancelled, with its extras. Refunds it from \
                    the booking's latest payment if it was cancelled at least 48 hours before the start.

                    - Refunds at most `amount`, capped at what is left of the payment after earlier refunds.
                    - Stored in `refunds` + `item_refund`, only when money was refunded.
                    - Safe to receive twice: a room already refunded from that payment is ignored.
                    - Never refunded after the whole booking was refunded from the same payment.""",
            payloadType = ItemCancelledEvent.class))
    @KafkaAsyncOperationBinding(groupId = PAYMENT_SERVICE_GROUP,
            messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = BOOKING_ID_KEY_DESCRIPTION, example = BOOKING_ID_KEY_EXAMPLE)))
    @KafkaListener(topics = PAYMENT_ITEM_CANCELLED)
    public void onItemCancelled(String itemCancelledJson){
        ItemCancelledEvent itemCancelledEvent = itemCancelledEventReader.readItemCancelled(itemCancelledJson);
        itemRefundService.refundCancelledItem(itemCancelledEvent);
    }

    /**
     * One extra on a room was cancelled.
     *
     * @param addonCancelledJson the event's JSON text; the record's key is the bookingId
     */
    @AsyncListener(operation = @AsyncOperation(
            channelName = PAYMENT_ADDON_CANCELLED,
            description = """
                    Sent by the booking-service when one extra on a room of a paid booking is cancelled. Refunds it from the \
                    booking's latest payment if it was cancelled at least 48 hours before the start.

                    - Refunds at most `amount`, capped at what is left of the payment after earlier refunds.
                    - Stored in `refunds` + `addon_refund`, only when money was refunded.
                    - Safe to receive twice: an extra already refunded from that payment is ignored.
                    - Never refunded after the whole booking was refunded from the same payment.""",
            payloadType = AddonCancelledEvent.class))
    @KafkaAsyncOperationBinding(groupId = PAYMENT_SERVICE_GROUP,
            messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = BOOKING_ID_KEY_DESCRIPTION, example = BOOKING_ID_KEY_EXAMPLE)))
    @KafkaListener(topics = PAYMENT_ADDON_CANCELLED)
    public void onAddonCancelled(String addonCancelledJson){
        AddonCancelledEvent addonCancelledEvent = addonCancelledEventReader.readAddonCancelled(addonCancelledJson);
        addonRefundService.refundCancelledAddon(addonCancelledEvent);
    }

    /**
     * A booking was paid but the booking-service could not save it.
     *
     * @param bookingSaveFailedJson the event's JSON text; the record's key is the bookingId
     */
    @AsyncListener(operation = @AsyncOperation(
            channelName = PAYMENT_BOOKING_SAVE_FAILED,
            description = """
                    Sent by the booking-service when a booking was paid but could not be saved: the guest paid and has no \
                    booking. Refunds the booking's latest payment in full, whatever the time.

                    - The refund is what the payment charged, minus earlier refunds. The event's `amount` is not used.
                    - Stored in `refunds` + `booking_refund`, with the deadline marked as ignored.
                    - Safe to receive twice: a booking already refunded from that payment is ignored.""",
            payloadType = BookingSaveFailedEvent.class))
    @KafkaAsyncOperationBinding(groupId = PAYMENT_SERVICE_GROUP,
            messageBinding = @KafkaAsyncMessageBinding(key = @KafkaAsyncKey(description = BOOKING_ID_KEY_DESCRIPTION, example = BOOKING_ID_KEY_EXAMPLE)))
    @KafkaListener(topics = PAYMENT_BOOKING_SAVE_FAILED)
    public void onBookingSaveFailed(String bookingSaveFailedJson){
        BookingSaveFailedEvent bookingSaveFailedEvent = bookingSaveFailedEventReader.readBookingSaveFailed(bookingSaveFailedJson);
        unsavedBookingRefundService.refundUnsavedBooking(bookingSaveFailedEvent);
    }
}
