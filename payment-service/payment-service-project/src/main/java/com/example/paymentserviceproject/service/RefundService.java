package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedBookingCache;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.exception.ConflictException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
import com.example.paymentserviceproject.model.BookingRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.processor.RefundOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.RefundRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(RefundService.class);
    // Only reaches the logs: it makes Kafka retry the event
    private static final String BOOKING_LOCKED = "Another payment operation is running for this booking";
    // Only reaches the logs: it makes Kafka retry the event
    private static final String REFUND_DECLINED = "The payment provider declined the refund";

    private final PaymentLock paymentLock;
    private final RefundedBookingCache refundedBookingCache;
    private final PaymentRepository paymentRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final RefundableAmountService refundableAmountService;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentLock             the per-booking lock
     * @param refundedBookingCache    remembers refunds made by earlier tries
     * @param paymentRepository       the charge attempts
     * @param bookingRefundRepository the refunded bookings
     * @param refundableAmountService works out what is left of a payment to refund
     * @param cardProcessor           the payment provider
     * @param clock                   the clock every "now" and the server's time zone are read from
     */
    public RefundService(PaymentLock paymentLock, RefundedBookingCache refundedBookingCache,
                         PaymentRepository paymentRepository, BookingRefundRepository bookingRefundRepository,
                         RefundableAmountService refundableAmountService, SimulatedCardProcessor cardProcessor,
                         Clock clock){
        this.paymentLock = paymentLock;
        this.refundedBookingCache = refundedBookingCache;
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
     * @throws ConflictException if another operation on the booking is running, so the event is retried
     * @throws org.springframework.dao.DataAccessException if Redis or the database fails
     *         ({@code CannotCreateTransactionException} if the database is down when a query starts),
     *         so the event is retried
     */
    public void refundCancelledBooking(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        String lockToken = paymentLock.tryAcquire(bookingId)
                .orElseThrow(() -> new ConflictException(BOOKING_LOCKED));
        try {
            refundWhileLocked(bookingCancelledEvent);
        } finally {
            paymentLock.release(bookingId, lockToken);
        }
    }

    private void refundWhileLocked(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        boolean isAlreadyRecorded = bookingRefundRepository.existsById(bookingId);
        if (isAlreadyRecorded){
            log.info("Booking {} was already refunded; the event is a repeat", bookingId);
            return;
        }
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        if (successfulPayment.isEmpty()){
            log.warn("Booking {} was cancelled but has no successful payment; nothing is refunded", bookingId);
            return;
        }
        Payment paidPayment = successfulPayment.orElseThrow();
        ZoneId serverZone = clock.getZone();
        boolean isRefundable = RefundRules.isRefundable(bookingCancelledEvent.startTime(),
                bookingCancelledEvent.cancelledAt(), bookingCancelledEvent.ignoreRefundDeadline(), serverZone);
        if (!isRefundable){
            log.info("Booking {} was cancelled after the refund deadline; nothing is refunded", bookingId);
            return;
        }
        refundPayment(bookingCancelledEvent, paidPayment);
    }

    private void refundPayment(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment){
        UUID bookingId = bookingCancelledEvent.bookingId();
        // What is left of the payment after the rooms and extras refunded on their own
        int refundableAmount = refundableAmountService.refundableAmountOf(paidPayment);
        if (refundableAmount <= 0){
            log.info("Booking {} has nothing left to refund; nothing is refunded", bookingId);
            return;
        }
        // Never more than is left
        int refundAmount = Math.min(bookingCancelledEvent.amount(), refundableAmount);
        refundOnce(bookingId, paidPayment, refundAmount);
        saveBookingRefund(bookingCancelledEvent, paidPayment, refundAmount);
    }

    private void refundOnce(UUID bookingId, Payment paidPayment, int refundAmount){
        boolean isAlreadyRefunded = refundedBookingCache.isRefunded(bookingId);
        if (isAlreadyRefunded){
            log.info("Booking {} was already refunded by an earlier try; only its record is saved", bookingId);
            return;
        }
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException(REFUND_DECLINED);
        refundedBookingCache.markRefunded(bookingId);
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
            log.info("Booking {} was refunded by another instance meanwhile; the event is a repeat", bookingId);
        }
    }
}
