package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.HeldPaymentLock;
import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.exception.BookingLockedException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.processor.RefundOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.RefundRules;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

/**
 * Refunds a cancelled booking from its latest payment, at most once per payment
 * and never more than is left of it. Only one operation on a booking runs at a
 * time (the lock), a refund is never repeated by a retry (the refunded flag),
 * and a payment's booking is refunded once (the booking refund record).
 * <p>
 * Not one transaction: no database connection is held while the refund runs.
 * Any exception makes Kafka retry the event.
 */
@Service
public class RefundService {

    private final PaymentLock paymentLock;
    private final RefundedCache refundedCache;
    private final PaymentRepository paymentRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final RefundableAmountService refundableAmountService;
    private final RefundRecordService refundRecordService;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentLock             the per-booking lock
     * @param refundedCache           remembers refunds made by earlier tries
     * @param paymentRepository       the payments
     * @param bookingRefundRepository the refunded bookings
     * @param refundableAmountService works out what is left of a payment to refund
     * @param refundRecordService     records refunds that were made
     * @param cardProcessor           the payment provider
     * @param clock                   the clock the server's time zone is read from
     */
    public RefundService(PaymentLock paymentLock, RefundedCache refundedCache,
                         PaymentRepository paymentRepository, BookingRefundRepository bookingRefundRepository,
                         RefundableAmountService refundableAmountService, RefundRecordService refundRecordService,
                         SimulatedCardProcessor cardProcessor, Clock clock){
        this.paymentLock = paymentLock;
        this.refundedCache = refundedCache;
        this.paymentRepository = paymentRepository;
        this.bookingRefundRepository = bookingRefundRepository;
        this.refundableAmountService = refundableAmountService;
        this.refundRecordService = refundRecordService;
        this.cardProcessor = cardProcessor;
        this.clock = clock;
    }

    /**
     * Refunds a cancelled booking if the 48 h rule allows it. A booking that is
     * not refunded gets no record.
     *
     * @param bookingCancelledEvent the cancellation, with every field present and valid
     * @throws BookingLockedException  if another operation on the booking is running, so the event is retried
     * @throws RefundDeclinedException if the provider declined the refund, so the event is retried
     * @throws org.springframework.dao.DataAccessException if Redis or the database fails
     *         ({@code CannotCreateTransactionException} if the database is down when a query starts),
     *         so the event is retried
     */
    public void refundCancelledBooking(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        HeldPaymentLock heldLock = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(bookingCancelledEvent);
        } finally {
            paymentLock.release(heldLock);
        }
    }

    /**
     * Decides whether the booking gets money back, and refunds it if so. Runs
     * while the booking's lock is held. Stops quietly when the booking has no
     * payment, its latest payment's refund is already recorded, or the booking
     * was cancelled after the refund deadline.
     *
     * @param bookingCancelledEvent the cancellation
     */
    private void refundWhileLocked(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        Optional<Payment> latestPayment = paymentRepository.findFirstByBookingIdOrderByCreatedAtDesc(bookingId);
        // No payment: nothing to refund (the event holds data that does not match a payment)
        if (latestPayment.isEmpty()) return;
        Payment paidPayment = latestPayment.orElseThrow();
        // Only the record counts here: a refund that was flagged but not recorded must still reach
        // refundOnce, which skips the refund, and then its record is saved
        boolean isAlreadyRecorded = bookingRefundRepository.existsByRefundPayment(paidPayment);
        // A repeat: nothing to do
        if (isAlreadyRecorded) return;
        ZoneId serverZone = clock.getZone();
        boolean isRefundable = RefundRules.isRefundable(bookingCancelledEvent.startTime(),
                bookingCancelledEvent.cancelledAt(), bookingCancelledEvent.ignoreRefundDeadline(), serverZone);
        // Cancelled after the refund deadline: no refund, no record
        if (!isRefundable) return;
        refundPayment(bookingCancelledEvent, paidPayment);
    }

    /**
     * Refunds what is left of the payment, at most the event's amount, and
     * records it. Nothing left: no refund and no record.
     *
     * @param bookingCancelledEvent the cancellation
     * @param paidPayment           the booking's latest payment
     */
    private void refundPayment(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment){
        // What is left of the payment after every refund recorded for it
        int refundableAmount = refundableAmountService.refundableAmountOf(paidPayment);
        // Nothing left: no refund, no record
        if (refundableAmount <= 0) return;
        // Never more than is left
        int refundAmount = Math.min(bookingCancelledEvent.amount(), refundableAmount);
        refundOnce(paidPayment, refundAmount);
        saveBookingRefund(bookingCancelledEvent, paidPayment, refundAmount);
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
     * Records the booking's refund.
     *
     * @param bookingCancelledEvent the cancellation
     * @param paidPayment           the payment refunded
     * @param refundAmount          what was refunded
     */
    private void saveBookingRefund(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment,
                                   int refundAmount){
        refundRecordService.recordBookingRefund(paidPayment, refundAmount, bookingCancelledEvent.cancelledAt(),
                bookingCancelledEvent.ignoreRefundDeadline());
    }
}
