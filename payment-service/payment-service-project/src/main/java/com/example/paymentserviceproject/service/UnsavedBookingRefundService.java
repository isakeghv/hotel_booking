package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.exception.BookingLockedException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
import com.example.paymentserviceproject.model.BookingRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.processor.RefundOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.RefundRules;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Refunds a booking that was paid but could not be saved by the booking-service,
 * in full and at most once: the guest has no booking. No 48 h rule and no cap:
 * the refund is what the payment charged. It is recorded in
 * {@code booking_refunds}, like a cancelled booking's refund, so a later
 * cancellation of the same booking is a repeat.
 * <p>
 * Not one transaction, like the charge: no database connection is held while
 * the refund runs. Any exception makes Kafka retry the event. Normal stops are
 * not logged.
 */
@Service
public class UnsavedBookingRefundService {

    private final PaymentLock paymentLock;
    private final RefundedCache refundedCache;
    private final PaymentRepository paymentRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentLock             the per-booking lock
     * @param refundedCache           remembers refunds made by earlier tries
     * @param paymentRepository       the charge attempts
     * @param bookingRefundRepository the refunded bookings
     * @param cardProcessor           the payment provider
     * @param clock                   the clock every "now" is read from
     */
    public UnsavedBookingRefundService(PaymentLock paymentLock, RefundedCache refundedCache,
                                       PaymentRepository paymentRepository,
                                       BookingRefundRepository bookingRefundRepository,
                                       SimulatedCardProcessor cardProcessor, Clock clock){
        this.paymentLock = paymentLock;
        this.refundedCache = refundedCache;
        this.paymentRepository = paymentRepository;
        this.bookingRefundRepository = bookingRefundRepository;
        this.cardProcessor = cardProcessor;
        this.clock = clock;
    }

    /**
     * Refunds the booking's payment in full, unless it was already refunded.
     *
     * @param bookingSaveFailedEvent the failed save, with every field present
     * @throws BookingLockedException  if another operation on the booking is running, so the event is retried
     * @throws RefundDeclinedException if the provider declined the refund, so the event is retried
     * @throws org.springframework.dao.DataAccessException if Redis or the database fails
     *         ({@code CannotCreateTransactionException} if the database is down when a query starts),
     *         so the event is retried
     */
    public void refundUnsavedBooking(BookingSaveFailedEvent bookingSaveFailedEvent){
        UUID bookingId = bookingSaveFailedEvent.bookingId();
        String lockToken = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(bookingSaveFailedEvent);
        } finally {
            paymentLock.release(bookingId, lockToken);
        }
    }

    /**
     * Refunds and records the booking's payment, while the booking's lock is
     * held. Stops quietly when the booking's refund is already recorded, or the
     * booking has no successful payment.
     *
     * @param bookingSaveFailedEvent the failed save
     */
    private void refundWhileLocked(BookingSaveFailedEvent bookingSaveFailedEvent){
        UUID bookingId = bookingSaveFailedEvent.bookingId();
        boolean isAlreadyRecorded = bookingRefundRepository.existsById(bookingId);
        // A repeat: the booking's refund is already recorded
        if (isAlreadyRecorded) return;
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        // No successful payment: nothing to refund (the event holds data that does not match a payment)
        if (successfulPayment.isEmpty()) return;
        Payment paidPayment = successfulPayment.orElseThrow();
        // In full: the guest has no booking. The event's amount is not used
        int refundAmount = paidPayment.getAmount();
        refundOnce(bookingId, paidPayment, refundAmount);
        saveBookingRefund(bookingSaveFailedEvent, paidPayment, refundAmount);
    }

    /**
     * Refunds the payment at the provider, unless an earlier try already did
     * (the booking's refunded flag), then flags the booking as refunded.
     *
     * @param bookingId    the booking
     * @param paidPayment  the booking's successful payment
     * @param refundAmount the amount to give back
     * @throws RefundDeclinedException if the provider declined the refund; the booking is not flagged,
     *                                 so the retry tries the refund again
     */
    private void refundOnce(UUID bookingId, Payment paidPayment, int refundAmount){
        boolean isAlreadyRefunded = refundedCache.isBookingRefunded(bookingId);
        // Refunded by an earlier try whose record failed: only the record is saved
        if (isAlreadyRefunded) return;
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException();
        refundedCache.markBookingRefunded(bookingId);
    }

    /**
     * Saves the booking's refund record: from the time the save failed, with the
     * deadline ignored. If another instance saved it meanwhile, the event counts
     * as a repeat; any other refused row is thrown, so the event is retried.
     *
     * @param bookingSaveFailedEvent the failed save
     * @param paidPayment            the payment refunded
     * @param refundAmount           what was refunded
     * @throws DataIntegrityViolationException if the row is refused for another reason than a repeat
     */
    private void saveBookingRefund(BookingSaveFailedEvent bookingSaveFailedEvent, Payment paidPayment,
                                   int refundAmount){
        UUID bookingId = bookingSaveFailedEvent.bookingId();
        // cancelled_at holds when the save failed: the moment the booking was given up
        Instant saveFailedAt = bookingSaveFailedEvent.failedAt();
        Instant recordedAt = Instant.now(clock);
        BookingRefund bookingRefund = new BookingRefund(bookingId, paidPayment, refundAmount, saveFailedAt,
                RefundRules.IS_DEADLINE_IGNORED_FOR_UNSAVED_BOOKING, recordedAt);
        try {
            bookingRefundRepository.saveAndFlush(bookingRefund);
        } catch (DataIntegrityViolationException ex){
            // Only a record saved by another instance meanwhile is a repeat. Any other refused row is retried
            boolean isSavedMeanwhile = bookingRefundRepository.existsById(bookingId);
            if (!isSavedMeanwhile) throw ex;
        }
    }
}
