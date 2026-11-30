package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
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
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

/**
 * Refunds a cancelled booking, at most once and never more than is left of the
 * payment. Only one operation on a booking runs at a time (the lock), a refund
 * is never repeated by a retry (the refunded flag), and a booking is never
 * refunded twice (the database).
 * <p>
 * Not one transaction, like the charge: no database connection is held while
 * the refund runs. Any exception makes Kafka retry the event.
 */
@Service
public class RefundService {

    private final PaymentLock paymentLock;
    private final RefundedCache refundedCache;
    private final PaymentRepository paymentRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final RefundableAmountService refundableAmountService;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentLock             the per-booking lock
     * @param refundedCache           remembers refunds made by earlier tries
     * @param paymentRepository       the charge attempts
     * @param bookingRefundRepository the refunded bookings
     * @param refundableAmountService works out what is left of a payment to refund
     * @param cardProcessor           the payment provider
     * @param clock                   the clock every "now" and the server's time zone are read from
     */
    public RefundService(PaymentLock paymentLock, RefundedCache refundedCache,
                         PaymentRepository paymentRepository, BookingRefundRepository bookingRefundRepository,
                         RefundableAmountService refundableAmountService, SimulatedCardProcessor cardProcessor,
                         Clock clock){
        this.paymentLock = paymentLock;
        this.refundedCache = refundedCache;
        this.paymentRepository = paymentRepository;
        this.bookingRefundRepository = bookingRefundRepository;
        this.refundableAmountService = refundableAmountService;
        this.cardProcessor = cardProcessor;
        this.clock = clock;
    }

    /**
     * Refunds a cancelled booking if the 48 h rule allows it. A booking that is
     * not refunded gets no record.
     *
     * @param bookingCancelledEvent the cancellation, with every field present and valid
     * @throws BookingLockedException if another operation on the booking is running, so the event is retried
     * @throws RefundDeclinedException if the provider declined the
     *         refund, so the event is retried
     * @throws org.springframework.dao.DataAccessException if Redis or the database fails
     *         ({@code CannotCreateTransactionException} if the database is down when a query starts),
     *         so the event is retried
     */
    public void refundCancelledBooking(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        String lockToken = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(bookingCancelledEvent);
        } finally {
            paymentLock.release(bookingId, lockToken);
        }
    }

    private void refundWhileLocked(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        boolean isAlreadyRecorded = bookingRefundRepository.existsById(bookingId);
        // A repeat: nothing to do
        if (isAlreadyRecorded) return;
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        // No successful payment: nothing to refund (the event holds data that does not match a payment)
        if (successfulPayment.isEmpty()) return;
        Payment paidPayment = successfulPayment.orElseThrow();
        ZoneId serverZone = clock.getZone();
        boolean isRefundable = RefundRules.isRefundable(bookingCancelledEvent.startTime(),
                bookingCancelledEvent.cancelledAt(), bookingCancelledEvent.ignoreRefundDeadline(), serverZone);
        // Cancelled after the refund deadline: no refund, no record
        if (!isRefundable) return;
        refundPayment(bookingCancelledEvent, paidPayment);
    }

    private void refundPayment(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment){
        UUID bookingId = bookingCancelledEvent.bookingId();
        // What is left of the payment after the rooms and extras refunded on their own
        int refundableAmount = refundableAmountService.refundableAmountOf(paidPayment);
        // Nothing left: no refund, no record
        if (refundableAmount <= 0) return;
        // Never more than is left
        int refundAmount = Math.min(bookingCancelledEvent.amount(), refundableAmount);
        refundOnce(bookingId, paidPayment, refundAmount);
        saveBookingRefund(bookingCancelledEvent, paidPayment, refundAmount);
    }

    private void refundOnce(UUID bookingId, Payment paidPayment, int refundAmount){
        boolean isAlreadyRefunded = refundedCache.isBookingRefunded(bookingId);
        // Refunded by an earlier try whose record failed: only the record is saved
        if (isAlreadyRefunded) return;
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException();
        refundedCache.markBookingRefunded(bookingId);
    }

    private void saveBookingRefund(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment, int refundAmount){
        UUID bookingId = bookingCancelledEvent.bookingId();
        Instant recordedAt = Instant.now(clock);
        BookingRefund bookingRefund = new BookingRefund(bookingId, paidPayment, refundAmount,
                bookingCancelledEvent.cancelledAt(), bookingCancelledEvent.ignoreRefundDeadline(), recordedAt);
        try {
            bookingRefundRepository.saveAndFlush(bookingRefund);
        } catch (DataIntegrityViolationException ex){
            // Only a record saved by another instance meanwhile is a repeat. Any other refused row is retried
            boolean isSavedMeanwhile = bookingRefundRepository.existsById(bookingId);
            if (!isSavedMeanwhile) throw ex;
        }
    }
}
