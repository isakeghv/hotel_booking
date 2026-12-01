package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.service.AddonRefundService;
import com.example.paymentserviceproject.service.ItemRefundService;
import com.example.paymentserviceproject.service.RefundService;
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

    private final BookingCancelledEventReader bookingCancelledEventReader;
    private final ItemCancelledEventReader itemCancelledEventReader;
    private final AddonCancelledEventReader addonCancelledEventReader;
    private final RefundService refundService;
    private final ItemRefundService itemRefundService;
    private final AddonRefundService addonRefundService;

    /**
     * @param bookingCancelledEventReader reads booking cancellations
     * @param itemCancelledEventReader    reads room cancellations
     * @param addonCancelledEventReader   reads extra cancellations
     * @param refundService               refunds cancelled bookings
     * @param itemRefundService           refunds cancelled rooms
     * @param addonRefundService          refunds cancelled extras
     */
    public RefundEventListener(BookingCancelledEventReader bookingCancelledEventReader,
                               ItemCancelledEventReader itemCancelledEventReader,
                               AddonCancelledEventReader addonCancelledEventReader, RefundService refundService,
                               ItemRefundService itemRefundService, AddonRefundService addonRefundService){
        this.bookingCancelledEventReader = bookingCancelledEventReader;
        this.itemCancelledEventReader = itemCancelledEventReader;
        this.addonCancelledEventReader = addonCancelledEventReader;
        this.refundService = refundService;
        this.itemRefundService = itemRefundService;
        this.addonRefundService = addonRefundService;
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
}
