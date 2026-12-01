package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.HeldPaymentLock;
import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.exception.BookingLockedException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.processor.RefundOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.RefundRules;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Refunds a booking that was paid but could not be saved by the booking-service,
 * in full and at most once per payment: the guest has no booking. No 48 h rule
 * and no cap: the refund is what the latest payment charged. It is recorded as a
 * booking refund, like a cancelled booking's refund, so a later cancellation of
 * the same booking is a repeat.
 * <p>
 * Not one transaction: no database connection is held while the refund runs.
 * Any exception makes Kafka retry the event. Normal stops are not logged.
 */
@Service
public class UnsavedBookingRefundService {

    private final PaymentLock paymentLock;
    private final RefundedCache refundedCache;
    private final PaymentRepository paymentRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final RefundRecordService refundRecordService;
    private final SimulatedCardProcessor cardProcessor;

    /**
     * @param paymentLock             the per-booking lock
     * @param refundedCache           remembers refunds made by earlier tries
     * @param paymentRepository       the payments
     * @param bookingRefundRepository the refunded bookings
     * @param refundRecordService     records refunds that were made
     * @param cardProcessor           the payment provider
     */
    public UnsavedBookingRefundService(PaymentLock paymentLock, RefundedCache refundedCache,
                                       PaymentRepository paymentRepository,
                                       BookingRefundRepository bookingRefundRepository,
                                       RefundRecordService refundRecordService,
                                       SimulatedCardProcessor cardProcessor){
        this.paymentLock = paymentLock;
        this.refundedCache = refundedCache;
        this.paymentRepository = paymentRepository;
        this.bookingRefundRepository = bookingRefundRepository;
        this.refundRecordService = refundRecordService;
        this.cardProcessor = cardProcessor;
    }

    /**
     * Refunds the booking's latest payment in full, unless it was already refunded.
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
        HeldPaymentLock heldLock = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(bookingSaveFailedEvent);
        } finally {
            paymentLock.release(heldLock);
        }
    }

    /**
     * Refunds and records the booking's latest payment, while the booking's lock
     * is held. Stops quietly when the booking has no payment, or its latest
     * payment's refund is already recorded.
     *
     * @param bookingSaveFailedEvent the failed save
     */
    private void refundWhileLocked(BookingSaveFailedEvent bookingSaveFailedEvent){
        UUID bookingId = bookingSaveFailedEvent.bookingId();
        Optional<Payment> latestPayment = paymentRepository.findFirstByBookingIdOrderByCreatedAtDesc(bookingId);
        // No payment: nothing to refund (the event holds data that does not match a payment)
        if (latestPayment.isEmpty()) return;
        Payment paidPayment = latestPayment.orElseThrow();
        // Only the record counts here: a refund that was flagged but not recorded must still reach
        // refundOnce, which skips the refund, and then its record is saved
        boolean isAlreadyRecorded = bookingRefundRepository.existsByRefundPayment(paidPayment);
        // A repeat: the payment's booking refund is already recorded
        if (isAlreadyRecorded) return;
        // In full: the guest has no booking. The event's amount is not used
        int refundAmount = paidPayment.getAmount();
        refundOnce(paidPayment, refundAmount);
        saveBookingRefund(bookingSaveFailedEvent, paidPayment, refundAmount);
    }

    /**
     * Refunds the payment at the provider, unless an earlier try already did
     * (the booking's refunded flag for this payment), then flags it as refunded.
     *
     * @param paidPayment  the booking's latest payment
     * @param refundAmount the amount to give back
     * @throws RefundDeclinedException if the provider declined the refund; nothing is flagged,
     *                                 so the retry tries the refund again
     */
    private void refundOnce(Payment paidPayment, int refundAmount){
        boolean isAlreadyRefunded = refundedCache.isBookingRefunded(paidPayment);
        // Refunded by an earlier try whose record failed: only the record is saved
        if (isAlreadyRefunded) return;
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException();
        refundedCache.markBookingRefunded(paidPayment);
    }

    /**
     * Records the booking's refund: from the time the save failed, with the
     * deadline ignored.
     *
     * @param bookingSaveFailedEvent the failed save
     * @param paidPayment            the payment refunded
     * @param refundAmount           what was refunded
     */
    private void saveBookingRefund(BookingSaveFailedEvent bookingSaveFailedEvent, Payment paidPayment,
                                   int refundAmount){
        // cancelled_at holds when the save failed: the moment the booking was given up
        Instant saveFailedAt = bookingSaveFailedEvent.failedAt();
        refundRecordService.recordBookingRefund(paidPayment, refundAmount, saveFailedAt,
                RefundRules.IS_DEADLINE_IGNORED_FOR_UNSAVED_BOOKING);
    }
}
