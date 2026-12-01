package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.HeldPaymentLock;
import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.exception.BookingLockedException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.processor.RefundOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.RefundRules;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

/**
 * Refunds a cancelled part of a booking (a room or an extra) from the booking's
 * latest payment, at most once per payment and never more than is left of it.
 * The flow is the same for both kinds; the steps that differ come in through a
 * {@link PartRefundKind}. It runs under the booking's lock, like every payment
 * operation of the booking, and a part is never refunded once its whole booking
 * was refunded from that payment.
 * <p>
 * Not one transaction: no database connection is held while the refund runs.
 * Any exception makes Kafka retry the event. A part that gets nothing back is
 * not recorded and not logged: it is a normal outcome.
 */
@Service
public class PartRefundService {

    private final PaymentLock paymentLock;
    private final PaymentRepository paymentRepository;
    private final RefundedBookingService refundedBookingService;
    private final RefundableAmountService refundableAmountService;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentLock             the per-booking lock
     * @param paymentRepository       the payments
     * @param refundedBookingService  tells whether a payment's booking was refunded
     * @param refundableAmountService works out what is left of a payment to refund
     * @param cardProcessor           the payment provider
     * @param clock                   the clock the server's time zone is read from
     */
    public PartRefundService(PaymentLock paymentLock, PaymentRepository paymentRepository,
                             RefundedBookingService refundedBookingService,
                             RefundableAmountService refundableAmountService, SimulatedCardProcessor cardProcessor,
                             Clock clock){
        this.paymentLock = paymentLock;
        this.paymentRepository = paymentRepository;
        this.refundedBookingService = refundedBookingService;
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
        HeldPaymentLock heldLock = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(partCancelledEvent, refundKind);
        } finally {
            paymentLock.release(heldLock);
        }
    }

    /**
     * Decides whether the part gets money back, and refunds it if so. Runs while
     * the booking's lock is held. Stops quietly when the booking has no payment,
     * the part or its booking was already refunded from it, or the part was
     * cancelled after the refund deadline. A part an earlier try refunded but
     * could not record is recorded before anything else is checked, so a booking
     * refund in between never leaves it unrecorded.
     *
     * @param partCancelledEvent the part's cancellation
     * @param refundKind         the steps that belong to the part's kind
     */
    private void refundWhileLocked(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind){
        UUID bookingId = partCancelledEvent.bookingId();
        Optional<Payment> latestPayment = paymentRepository.findFirstByBookingIdOrderByCreatedAtDesc(bookingId);
        // No payment: nothing to refund (the event holds data that does not match a payment)
        if (latestPayment.isEmpty()) return;
        Payment paidPayment = latestPayment.orElseThrow();
        UUID partId = partCancelledEvent.partId();
        boolean isPartRecorded = refundKind.isRefundRecorded(paidPayment, partId);
        // A repeat: nothing to do
        if (isPartRecorded) return;
        Optional<Integer> earlierRefundAmount = refundKind.earlierRefundAmount(paidPayment, partId);
        if (earlierRefundAmount.isPresent()){
            // Refunded by an earlier try whose record failed: only the record is saved, with the amount
            // refunded then. What is left may have changed meanwhile, so it is not worked out again
            int refundedAmount = earlierRefundAmount.orElseThrow();
            refundKind.saveRefundRecord(partCancelledEvent, paidPayment, refundedAmount);
            return;
        }
        boolean isBookingRefunded = refundedBookingService.isBookingRefunded(paidPayment);
        // The part was refunded with its whole booking: a booking refund ends the booking for this payment
        if (isBookingRefunded) return;
        ZoneId serverZone = clock.getZone();
        boolean isRefundable = RefundRules.isRefundable(partCancelledEvent.startTime(),
                partCancelledEvent.cancelledAt(), partCancelledEvent.ignoreRefundDeadline(), serverZone);
        // Cancelled after the refund deadline: no refund, no record
        if (!isRefundable) return;
        refundPayment(partCancelledEvent, refundKind, paidPayment);
    }

    /**
     * Refunds the part, at most what is left of the payment, and records it.
     * Nothing left of the payment: no refund and no record.
     *
     * @param partCancelledEvent the part's cancellation
     * @param refundKind         the steps that belong to the part's kind
     * @param paidPayment        the booking's latest payment
     */
    private void refundPayment(PartCancelledEvent partCancelledEvent, PartRefundKind refundKind, Payment paidPayment){
        // What is left of the payment after every refund recorded for it
        int refundableAmount = refundableAmountService.refundableAmountOf(paidPayment);
        // Nothing left: no refund, no record
        if (refundableAmount <= 0) return;
        // Never more than is left
        int refundAmount = Math.min(partCancelledEvent.amount(), refundableAmount);
        UUID partId = partCancelledEvent.partId();
        refundPart(partId, refundKind, paidPayment, refundAmount);
        refundKind.saveRefundRecord(partCancelledEvent, paidPayment, refundAmount);
    }

    /**
     * Refunds the part at the provider, then remembers the amount in its
     * refunded flag, so a retry after a failed record only saves the record.
     *
     * @param partId       the room's or extra's id
     * @param refundKind   the steps that belong to the part's kind
     * @param paidPayment  the booking's latest payment
     * @param refundAmount the amount to give back
     * @throws RefundDeclinedException if the provider declined the refund; the part is not flagged,
     *                                 so the retry tries the refund again
     */
    private void refundPart(UUID partId, PartRefundKind refundKind, Payment paidPayment, int refundAmount){
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException();
        refundKind.rememberRefundAmount(paidPayment, partId, refundAmount);
    }
}
