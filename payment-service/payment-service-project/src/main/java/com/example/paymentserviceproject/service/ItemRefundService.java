package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.exception.BookingLockedException;
import com.example.paymentserviceproject.exception.RefundDeclinedException;
import com.example.paymentserviceproject.model.ItemRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.processor.RefundOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import com.example.paymentserviceproject.repository.ItemRefundRepository;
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
 * Refunds a cancelled room (with its extras), at most once and never more than
 * is left of the payment. It runs under the booking's lock, like every payment
 * operation of the booking, and a room is never refunded once its whole booking
 * was refunded.
 * <p>
 * Not one transaction, like the charge: no database connection is held while
 * the refund runs. Any exception makes Kafka retry the event. A room that gets
 * nothing back is not recorded and not logged: it is a normal outcome.
 */
@Service
public class ItemRefundService {

    private final PaymentLock paymentLock;
    private final RefundedCache refundedCache;
    private final PaymentRepository paymentRepository;
    private final ItemRefundRepository itemRefundRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final RefundableAmountService refundableAmountService;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentLock             the per-booking lock
     * @param refundedCache           remembers refunds made by earlier tries
     * @param paymentRepository       the charge attempts
     * @param itemRefundRepository    the refunded rooms
     * @param bookingRefundRepository the refunded bookings
     * @param refundableAmountService works out what is left of a payment to refund
     * @param cardProcessor           the payment provider
     * @param clock                   the clock every "now" and the server's time zone are read from
     */
    public ItemRefundService(PaymentLock paymentLock, RefundedCache refundedCache,
                             PaymentRepository paymentRepository, ItemRefundRepository itemRefundRepository,
                             BookingRefundRepository bookingRefundRepository,
                             RefundableAmountService refundableAmountService, SimulatedCardProcessor cardProcessor,
                             Clock clock){
        this.paymentLock = paymentLock;
        this.refundedCache = refundedCache;
        this.paymentRepository = paymentRepository;
        this.itemRefundRepository = itemRefundRepository;
        this.bookingRefundRepository = bookingRefundRepository;
        this.refundableAmountService = refundableAmountService;
        this.cardProcessor = cardProcessor;
        this.clock = clock;
    }

    /**
     * Refunds a cancelled room if the 48 h rule allows it and something is left
     * of the payment. A room that is not refunded gets no record.
     *
     * @param itemCancelledEvent the cancellation, with every field present and valid
     * @throws BookingLockedException  if another operation on the booking is running, so the event is retried
     * @throws RefundDeclinedException if the provider declined the refund, so the event is retried
     * @throws org.springframework.dao.DataAccessException if Redis or the database fails
     *         ({@code CannotCreateTransactionException} if the database is down when a query starts),
     *         so the event is retried
     */
    public void refundCancelledItem(ItemCancelledEvent itemCancelledEvent){
        UUID bookingId = itemCancelledEvent.bookingId();
        String lockToken = paymentLock.tryAcquire(bookingId)
                .orElseThrow(BookingLockedException::new);
        try {
            refundWhileLocked(itemCancelledEvent);
        } finally {
            paymentLock.release(bookingId, lockToken);
        }
    }

    /**
     * Decides whether the room gets money back, and refunds it if so. Runs while
     * the booking's lock is held. Stops quietly when the room or its booking was
     * already refunded, the booking has no successful payment, or the room was
     * cancelled after the refund deadline.
     *
     * @param itemCancelledEvent the room's cancellation
     */
    private void refundWhileLocked(ItemCancelledEvent itemCancelledEvent){
        boolean isAlreadyRefunded = isAlreadyRefunded(itemCancelledEvent);
        // A repeat, or the room was refunded with its whole booking: nothing to do
        if (isAlreadyRefunded) return;
        UUID bookingId = itemCancelledEvent.bookingId();
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        // No successful payment: nothing to refund (the event holds data that does not match a payment)
        if (successfulPayment.isEmpty()) return;
        Payment paidPayment = successfulPayment.orElseThrow();
        ZoneId serverZone = clock.getZone();
        boolean isRefundable = RefundRules.isRefundable(itemCancelledEvent.startTime(),
                itemCancelledEvent.cancelledAt(), itemCancelledEvent.ignoreRefundDeadline(), serverZone);
        // Cancelled after the refund deadline: no refund, no record
        if (!isRefundable) return;
        refundPayment(itemCancelledEvent, paidPayment);
    }

    /**
     * Tells whether the room must not be refunded again: it has its own refund
     * record, or its whole booking was refunded (recorded, or flagged by a try
     * whose record failed). A booking refund ends the booking, so none of its
     * rooms is refunded after it.
     *
     * @param itemCancelledEvent the room's cancellation
     * @return true if the room or its booking was already refunded
     */
    private boolean isAlreadyRefunded(ItemCancelledEvent itemCancelledEvent){
        boolean isItemRecorded = itemRefundRepository.existsById(itemCancelledEvent.itemId());
        if (isItemRecorded) return true;
        UUID bookingId = itemCancelledEvent.bookingId();
        boolean isBookingRecorded = bookingRefundRepository.existsById(bookingId);
        return isBookingRecorded || refundedCache.isBookingRefunded(bookingId);
    }

    /**
     * Refunds the room, at most what is left of the payment, and records it. If
     * an earlier try already refunded the room but its record failed, only the
     * record is saved, with the amount refunded then. Nothing left of the
     * payment: no refund and no record.
     *
     * @param itemCancelledEvent the room's cancellation
     * @param paidPayment        the booking's successful payment
     */
    private void refundPayment(ItemCancelledEvent itemCancelledEvent, Payment paidPayment){
        Optional<Integer> earlierRefundAmount = refundedCache.refundedItemAmount(itemCancelledEvent.itemId());
        if (earlierRefundAmount.isPresent()){
            // Refunded by an earlier try whose record failed: only the record is saved, with the amount
            // refunded then. What is left may have changed meanwhile, so it is not worked out again
            int refundedAmount = earlierRefundAmount.orElseThrow();
            saveItemRefund(itemCancelledEvent, paidPayment, refundedAmount);
            return;
        }
        // What is left of the payment after the rooms and extras refunded on their own
        int refundableAmount = refundableAmountService.refundableAmountOf(paidPayment);
        // Nothing left: no refund, no record
        if (refundableAmount <= 0) return;
        // Never more than is left
        int refundAmount = Math.min(itemCancelledEvent.amount(), refundableAmount);
        refundRoom(itemCancelledEvent.itemId(), paidPayment, refundAmount);
        saveItemRefund(itemCancelledEvent, paidPayment, refundAmount);
    }

    /**
     * Refunds the room at the provider, then remembers the amount in its Redis
     * flag, so a retry after a failed record only saves the record.
     *
     * @param itemId       the room
     * @param paidPayment  the booking's successful payment
     * @param refundAmount the amount to give back
     * @throws RefundDeclinedException if the provider declined the refund; the room is not flagged,
     *                                 so the retry tries the refund again
     */
    private void refundRoom(UUID itemId, Payment paidPayment, int refundAmount){
        RefundOutcome refundOutcome = cardProcessor.refund(paidPayment, refundAmount);
        // Not flagged when declined, so the retry tries the refund again
        if (refundOutcome == RefundOutcome.DECLINED) throw new RefundDeclinedException();
        refundedCache.markItemRefunded(itemId, refundAmount);
    }

    /**
     * Saves the room's refund record. If another instance saved the same room's
     * record meanwhile, the event counts as a repeat; any other refused row is
     * thrown, so the event is retried.
     *
     * @param itemCancelledEvent the room's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     * @throws DataIntegrityViolationException if the row is refused for another reason than a repeat
     */
    private void saveItemRefund(ItemCancelledEvent itemCancelledEvent, Payment paidPayment, int refundAmount){
        UUID itemId = itemCancelledEvent.itemId();
        Instant recordedAt = Instant.now(clock);
        ItemRefund itemRefund = new ItemRefund(itemId, paidPayment, refundAmount,
                itemCancelledEvent.cancelledAt(), itemCancelledEvent.ignoreRefundDeadline(), recordedAt);
        try {
            itemRefundRepository.saveAndFlush(itemRefund);
        } catch (DataIntegrityViolationException ex){
            // Only a record saved by another instance meanwhile is a repeat. Any other refused row is retried
            boolean isSavedMeanwhile = itemRefundRepository.existsById(itemId);
            if (!isSavedMeanwhile) throw ex;
        }
    }
}
