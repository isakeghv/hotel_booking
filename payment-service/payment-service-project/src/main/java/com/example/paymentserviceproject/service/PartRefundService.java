package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.exception.BookingLockedException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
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
 * Refunds a cancelled part of a booking (a room or an extra), at most once and
 * never more than is left of the payment. The flow is the same for both kinds;
 * the steps that differ come in through a {@link PartRefundKind}. It runs under
 * the booking's lock, like every payment operation of the booking, and a part is
 * never refunded once its whole booking was refunded.
 * <p>
 * Not one transaction, like the charge: no database connection is held while
 * the refund runs. Any exception makes Kafka retry the event. A part that gets
 * nothing back is not recorded and not logged: it is a normal outcome.
 */
@Service
public class PartRefundService {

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
    public PartRefundService(PaymentLock paymentLock, RefundedCache refundedCache,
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
     * Refunds a cancelled room or extra if the 48 h rule allows it and something
     * is left of the payment. A part that is not refunded gets no record.
     *
     * @param partCancelledEvent the part's cancellation, with every field present and valid
     * @param refundKind         the steps that belong to the part's kind (its table and flag)
     * @throws BookingLockedException  if another operation on the booking is running, so the event is retried
     * @throws RefundDeclinedException if the provider declined the refund, so the event is retried
     * @throws org.springframework.dao.DataAccessException if Redis or the database fails
     *         ({@code CannotCreateTransactionException} if the database is down when a query starts),
     *         so the event is retried
     */
    public void refundCancelledPart(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind){
        UUID bookingId = partCancelledEvent.bookingId();
        String lockToken = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(partCancelledEvent, refundKind);
        } finally {
            paymentLock.release(bookingId, lockToken);
        }
    }

    /**
     * Decides whether the part gets money back, and refunds it if so. Runs while
     * the booking's lock is held. Stops quietly when the part or its booking was
     * already refunded, the booking has no successful payment, or the part was
     * cancelled after the refund deadline.
     *
     * @param partCancelledEvent the part's cancellation
     * @param refundKind         the steps that belong to the part's kind
     */
    private void refundWhileLocked(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind){
        boolean isAlreadyRefunded = isAlreadyRefunded(partCancelledEvent, refundKind);
        // A repeat, or the part was refunded with its whole booking: nothing to do
        if (isAlreadyRefunded) return;
        UUID bookingId = partCancelledEvent.bookingId();
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        // No successful payment: nothing to refund (the event holds data that does not match a payment)
        if (successfulPayment.isEmpty()) return;
        Payment paidPayment = successfulPayment.orElseThrow();
        ZoneId serverZone = clock.getZone();
        boolean isRefundable = RefundRules.isRefundable(partCancelledEvent.startTime(),
                partCancelledEvent.cancelledAt(), partCancelledEvent.ignoreRefundDeadline(), serverZone);
        // Cancelled after the refund deadline: no refund, no record
        if (!isRefundable) return;
        refundPayment(partCancelledEvent, refundKind, paidPayment);
    }

    /**
     * Tells whether the part must not be refunded again: it has its own refund
     * record, or its whole booking was refunded (recorded, or flagged by a try
     * whose record failed). A booking refund ends the booking, so none of its
     * parts is refunded after it.
     *
     * @param partCancelledEvent the part's cancellation
     * @param refundKind         the steps that belong to the part's kind
     * @return true if the part or its booking was already refunded
     */
    private boolean isAlreadyRefunded(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind){
        boolean isPartRecorded = refundKind.isRefundRecorded(partCancelledEvent.partId());
        if (isPartRecorded) return true;
        UUID bookingId = partCancelledEvent.bookingId();
        boolean isBookingRecorded = bookingRefundRepository.existsById(bookingId);
        return isBookingRecorded || refundedCache.isBookingRefunded(bookingId);
    }

    /**
     * Refunds the part, at most what is left of the payment, and records it. If
     * an earlier try already refunded the part but its record failed, only the
     * record is saved, with the amount refunded then. Nothing left of the
     * payment: no refund and no record.
     *
     * @param partCancelledEvent the part's cancellation
     * @param refundKind         the steps that belong to the part's kind
     * @param paidPayment        the booking's successful payment
     */
    private void refundPayment(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind, Payment paidPayment){
        UUID partId = partCancelledEvent.partId();
        Optional<Integer> earlierRefundAmount = refundKind.earlierRefundAmount(partId);
        if (earlierRefundAmount.isPresent()){
            // Refunded by an earlier try whose record failed: only the record is saved, with the amount
            // refunded then. What is left may have changed meanwhile, so it is not worked out again
            int refundedAmount = earlierRefundAmount.orElseThrow();
            saveRefundRecord(partCancelledEvent, refundKind, paidPayment, refundedAmount);
            return;
        }
        // What is left of the payment after the rooms and extras refunded on their own
        int refundableAmount = refundableAmountService.refundableAmountOf(paidPayment);
        // Nothing left: no refund, no record
        if (refundableAmount <= 0) return;
        // Never more than is left
        int refundAmount = Math.min(partCancelledEvent.amount(), refundableAmount);
        refundPart(partId, refundKind, paidPayment, refundAmount);
        saveRefundRecord(partCancelledEvent, refundKind, paidPayment, refundAmount);
    }

    /**
     * Refunds the part at the provider, then remembers the amount in its
     * refunded flag, so a retry after a failed record only saves the record.
     *
     * @param partId       the room's or extra's id
     * @param refundKind   the steps that belong to the part's kind
     * @param paidPayment  the booking's successful payment
     * @param refundAmount the amount to give back
     * @throws RefundDeclinedException if the provider declined the refund; the part is not flagged,
     *                                 so the retry tries the refund again
     */
    private void refundPart(UUID partId, PartRefundKind refundKind, Payment paidPayment, int refundAmount){
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException();
        refundKind.rememberRefundAmount(partId, refundAmount);
    }

    /**
     * Saves the part's refund record. If another instance saved the same part's
     * record meanwhile, the event counts as a repeat; any other refused row is
     * thrown, so the event is retried.
     *
     * @param partCancelledEvent the part's cancellation
     * @param refundKind         the steps that belong to the part's kind
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     * @throws DataIntegrityViolationException if the row is refused for another reason than a repeat
     */
    private void saveRefundRecord(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind,
                                  Payment paidPayment, int refundAmount){
        Instant recordedAt = Instant.now(clock);
        try {
            refundKind.saveRefundRecord(partCancelledEvent, paidPayment, refundAmount, recordedAt);
        } catch (DataIntegrityViolationException ex){
            // Only a record saved by another instance meanwhile is a repeat. Any other refused row is retried
            UUID partId = partCancelledEvent.partId();
            boolean isSavedMeanwhile = refundKind.isRefundRecorded(partId);
            if (!isSavedMeanwhile) throw ex;
        }
    }
}
