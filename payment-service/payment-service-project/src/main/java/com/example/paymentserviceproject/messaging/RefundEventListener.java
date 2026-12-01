package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.service.AddonRefundService;
import com.example.paymentserviceproject.service.ItemRefundService;
import com.example.paymentserviceproject.service.RefundService;
import com.example.paymentserviceproject.service.UnsavedBookingRefundService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Receives the refund events from the booking-service. Only reads each event
 * and hands it to its service: no logic. An exception makes Kafka retry the
 * event (see {@link KafkaErrorConfig}).
 */
@Component
public class RefundEventListener {

    // Package-private: FailedRefundRecoverer records a failed event by its topic
    static final String PAYMENT_BOOKING_CANCELLED = "payment-booking-cancelled";
    static final String PAYMENT_ITEM_CANCELLED = "payment-item-cancelled";
    static final String PAYMENT_ADDON_CANCELLED = "payment-addon-cancelled";
    static final String PAYMENT_BOOKING_SAVE_FAILED = "payment-booking-save-failed";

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
    @KafkaListener(topics = PAYMENT_BOOKING_SAVE_FAILED)
    public void onBookingSaveFailed(String bookingSaveFailedJson){
        BookingSaveFailedEvent bookingSaveFailedEvent = bookingSaveFailedEventReader.readBookingSaveFailed(bookingSaveFailedJson);
        unsavedBookingRefundService.refundUnsavedBooking(bookingSaveFailedEvent);
    }
}
