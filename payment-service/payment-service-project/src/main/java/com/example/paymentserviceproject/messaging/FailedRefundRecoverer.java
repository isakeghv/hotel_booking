package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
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
 * topic, then records it in {@code failed_refunds}. Today only
 * {@code payment-booking-cancelled} is received. An event that cannot be read is
 * only moved, not recorded.
 */
@Component
public class FailedRefundRecoverer implements ConsumerRecordRecoverer {

    private static final Logger log = LoggerFactory.getLogger(FailedRefundRecoverer.class);

    private final DeadLetterPublishingRecoverer deadLetterPublishingRecoverer;
    private final EventReader eventReader;
    private final FailedRefundService failedRefundService;

    /**
     * @param deadLetterPublishingRecoverer moves the event to its dead-letter topic
     * @param eventReader                   reads the event again, to record it
     * @param failedRefundService           records the failed refund
     */
    public FailedRefundRecoverer(DeadLetterPublishingRecoverer deadLetterPublishingRecoverer, EventReader eventReader,
                                 FailedRefundService failedRefundService){
        this.deadLetterPublishingRecoverer = deadLetterPublishingRecoverer;
        this.eventReader = eventReader;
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
        // The key (the bookingId) is logged, as the value may be unreadable
        log.error("Refund event on {} for booking {} moved to its dead-letter topic; the refund is not done",
                failedRecord.topic(), failedRecord.key(), failure);
        recordFailedRefund(failedRecord);
    }

    private void recordFailedRefund(ConsumerRecord<?, ?> failedRecord){
        Object failedValue = failedRecord.value();
        // Values are read as text (StringDeserializer): anything else cannot be a refund event, so nothing is recorded
        if (!(failedValue instanceof String failedEventJson)) return;
        BookingCancelledEvent bookingCancelledEvent;
        try {
            bookingCancelledEvent = eventReader.readBookingCancelled(failedEventJson);
        } catch (InvalidEventException ex){
            // An unreadable event is only kept in the dead-letter topic
            return;
        }
        try {
            failedRefundService.recordFailedBookingRefund(bookingCancelledEvent);
        } catch (RuntimeException ex){
            // Never rethrown: the event is already in its dead-letter topic, and a rethrow would make
            // the error handler deliver it again. While the database is down nothing can be recorded
            log.error("Could not record the failed refund of booking {}", bookingCancelledEvent.bookingId(), ex);
        }
    }
}
