package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.exception.InvalidEventException;
import com.example.paymentserviceproject.service.FailedRefundService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.stereotype.Component;

/**
 * Handles a refund event that failed its last try: moves it to its dead-letter
 * topic, then records it as a failed refund of a booking, a room, an extra, or a
 * booking that could not be saved, by the topic it came from. An event that
 * cannot be read is only moved, not recorded.
 */
@Component
public class FailedRefundRecoverer implements ConsumerRecordRecoverer {

    private static final Logger log = LoggerFactory.getLogger(FailedRefundRecoverer.class);

    private final DeadLetterPublishingRecoverer deadLetterPublishingRecoverer;
    private final BookingCancelledEventReader bookingCancelledEventReader;
    private final ItemCancelledEventReader itemCancelledEventReader;
    private final AddonCancelledEventReader addonCancelledEventReader;
    private final BookingSaveFailedEventReader bookingSaveFailedEventReader;
    private final FailedRefundService failedRefundService;

    /**
     * @param deadLetterPublishingRecoverer moves the event to its dead-letter topic
     * @param bookingCancelledEventReader   reads a failed booking cancellation again, to record it
     * @param itemCancelledEventReader      reads a failed room cancellation again, to record it
     * @param addonCancelledEventReader     reads a failed extra cancellation again, to record it
     * @param bookingSaveFailedEventReader  reads a failed booking save again, to record it
     * @param failedRefundService           records the failed refund
     */
    public FailedRefundRecoverer(DeadLetterPublishingRecoverer deadLetterPublishingRecoverer,
                                 BookingCancelledEventReader bookingCancelledEventReader,
                                 ItemCancelledEventReader itemCancelledEventReader,
                                 AddonCancelledEventReader addonCancelledEventReader,
                                 BookingSaveFailedEventReader bookingSaveFailedEventReader,
                                 FailedRefundService failedRefundService){
        this.deadLetterPublishingRecoverer = deadLetterPublishingRecoverer;
        this.bookingCancelledEventReader = bookingCancelledEventReader;
        this.itemCancelledEventReader = itemCancelledEventReader;
        this.addonCancelledEventReader = addonCancelledEventReader;
        this.bookingSaveFailedEventReader = bookingSaveFailedEventReader;
        this.failedRefundService = failedRefundService;
    }

    /**
     * Moves the event to its dead-letter topic first: that needs no database, so
     * it is the step that must not be missed. If publishing fails, the event is
     * tried again later.
     *
     * @param failedRecord the event that failed
     * @param failure      why it failed
     */
    @Override
    public void accept(ConsumerRecord<?, ?> failedRecord, Exception failure){
        deadLetterPublishingRecoverer.accept(failedRecord, failure);
        recordFailedRefund(failedRecord);
    }

    /**
     * Records the failed event by the topic it came from. Never throws: the event
     * is already in its dead-letter topic, and a rethrow would make the error
     * handler deliver it again. An unreadable event is not recorded; a failure to
     * record is logged, as it is then the only trace besides the dead-letter topic.
     *
     * @param failedRecord the event that failed
     */
    private void recordFailedRefund(ConsumerRecord<?, ?> failedRecord){
        Object failedValue = failedRecord.value();
        // Values are read as text (StringDeserializer): anything else cannot be a refund event, so nothing is recorded
        if (!(failedValue instanceof String failedEventJson)) return;
        String failedTopic = failedRecord.topic();
        try {
            switch (failedTopic){
                case RefundEventListener.PAYMENT_BOOKING_CANCELLED -> recordFailedBookingRefund(failedEventJson);
                case RefundEventListener.PAYMENT_ITEM_CANCELLED -> recordFailedItemRefund(failedEventJson);
                case RefundEventListener.PAYMENT_ADDON_CANCELLED -> recordFailedAddonRefund(failedEventJson);
                case RefundEventListener.PAYMENT_BOOKING_SAVE_FAILED -> recordFailedUnsavedBookingRefund(failedEventJson);
                // No refund listener on this topic: nothing to record
                default -> { }
            }
        } catch (InvalidEventException _){
            // An unreadable event is only kept in the dead-letter topic
        } catch (RuntimeException ex){
            // Never rethrown: the event is already in its dead-letter topic, and a rethrow would make
            // the error handler deliver it again. While the database is down nothing can be recorded
            log.error("Could not record the failed refund on {} for booking {}", failedTopic, failedRecord.key(), ex);
        }
    }

    /**
     * @param failedEventJson a failed booking cancellation's JSON text
     * @throws InvalidEventException if the event cannot be read
     */
    private void recordFailedBookingRefund(String failedEventJson){
        BookingCancelledEvent bookingCancelledEvent = bookingCancelledEventReader.readBookingCancelled(failedEventJson);
        failedRefundService.recordFailedBookingRefund(bookingCancelledEvent);
    }

    /**
     * @param failedEventJson a failed room cancellation's JSON text
     * @throws InvalidEventException if the event cannot be read
     */
    private void recordFailedItemRefund(String failedEventJson){
        ItemCancelledEvent itemCancelledEvent = itemCancelledEventReader.readItemCancelled(failedEventJson);
        failedRefundService.recordFailedItemRefund(itemCancelledEvent);
    }

    /**
     * @param failedEventJson a failed extra cancellation's JSON text
     * @throws InvalidEventException if the event cannot be read
     */
    private void recordFailedAddonRefund(String failedEventJson){
        AddonCancelledEvent addonCancelledEvent = addonCancelledEventReader.readAddonCancelled(failedEventJson);
        failedRefundService.recordFailedAddonRefund(addonCancelledEvent);
    }

    /**
     * @param failedEventJson a failed booking save's JSON text
     * @throws InvalidEventException if the event cannot be read
     */
    private void recordFailedUnsavedBookingRefund(String failedEventJson){
        BookingSaveFailedEvent bookingSaveFailedEvent = bookingSaveFailedEventReader.readBookingSaveFailed(failedEventJson);
        failedRefundService.recordFailedUnsavedBookingRefund(bookingSaveFailedEvent);
    }
}
