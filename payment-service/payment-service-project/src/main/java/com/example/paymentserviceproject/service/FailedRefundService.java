package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.model.FailedBookingRefund;
import com.example.paymentserviceproject.model.FailedItemRefund;
import com.example.paymentserviceproject.model.FailedRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.repository.FailedBookingRefundRepository;
import com.example.paymentserviceproject.repository.FailedItemRefundRepository;
import com.example.paymentserviceproject.repository.FailedRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Records refund events that failed their last retry, so a later fallback can
 * find them. A different job from refunding.
 * <p>
 * A row means "the event did not finish processing", not "this amount is owed":
 * the amount is the event's, before the 48 h rule and the cap, and the refund
 * may already have been made (only its record failed). Anything that acts on
 * these rows must check the refund tables, the refunded flags, the 48 h rule and
 * the cap again.
 */
@Service
public class FailedRefundService {

    private final PaymentRepository paymentRepository;
    private final FailedRefundRepository failedRefundRepository;
    private final FailedBookingRefundRepository failedBookingRefundRepository;
    private final FailedItemRefundRepository failedItemRefundRepository;
    private final Clock clock;

    /**
     * @param paymentRepository             the charge attempts
     * @param failedRefundRepository        the failed refunds
     * @param failedBookingRefundRepository the failed refunds of whole bookings
     * @param failedItemRefundRepository    the failed refunds of rooms
     * @param clock                         the clock every "now" is read from
     */
    public FailedRefundService(PaymentRepository paymentRepository, FailedRefundRepository failedRefundRepository,
                               FailedBookingRefundRepository failedBookingRefundRepository,
                               FailedItemRefundRepository failedItemRefundRepository, Clock clock){
        this.paymentRepository = paymentRepository;
        this.failedRefundRepository = failedRefundRepository;
        this.failedBookingRefundRepository = failedBookingRefundRepository;
        this.failedItemRefundRepository = failedItemRefundRepository;
        this.clock = clock;
    }

    /**
     * Records a booking's refund that failed its last retry, with the booking's
     * successful payment. A booking without one is not recorded: there was
     * nothing to refund. Both rows are saved in one transaction: a failed refund
     * always has its kind.
     *
     * @param bookingCancelledEvent the cancellation whose refund failed
     * @throws org.springframework.dao.DataAccessException if the database fails
     *         ({@code CannotCreateTransactionException} if it is down when a query starts)
     */
    @Transactional
    public void recordFailedBookingRefund(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        // No successful payment: there was nothing to refund, so nothing to record
        if (successfulPayment.isEmpty()) return;
        Payment paidPayment = successfulPayment.orElseThrow();
        saveFailedBookingRefund(bookingCancelledEvent, paidPayment);
    }

    /**
     * Records a room's refund that failed its last retry, with its booking's
     * successful payment. A booking without one is not recorded: there was
     * nothing to refund. Both rows are saved in one transaction: a failed refund
     * always has its kind.
     *
     * @param itemCancelledEvent the cancellation whose refund failed
     * @throws org.springframework.dao.DataAccessException if the database fails
     *         ({@code CannotCreateTransactionException} if it is down when a query starts)
     */
    @Transactional
    public void recordFailedItemRefund(ItemCancelledEvent itemCancelledEvent){
        UUID bookingId = itemCancelledEvent.bookingId();
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        // No successful payment: there was nothing to refund, so nothing to record
        if (successfulPayment.isEmpty()) return;
        Payment paidPayment = successfulPayment.orElseThrow();
        saveFailedItemRefund(itemCancelledEvent, paidPayment);
    }

    private void saveFailedBookingRefund(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment){
        FailedRefund savedFailedRefund = saveFailedRefund(paidPayment, bookingCancelledEvent.amount(),
                bookingCancelledEvent.cancelledAt(), bookingCancelledEvent.ignoreRefundDeadline());
        UUID bookingId = bookingCancelledEvent.bookingId();
        FailedBookingRefund failedBookingRefund = new FailedBookingRefund(savedFailedRefund, bookingId);
        failedBookingRefundRepository.save(failedBookingRefund);
    }

    private void saveFailedItemRefund(ItemCancelledEvent itemCancelledEvent, Payment paidPayment){
        FailedRefund savedFailedRefund = saveFailedRefund(paidPayment, itemCancelledEvent.amount(),
                itemCancelledEvent.cancelledAt(), itemCancelledEvent.ignoreRefundDeadline());
        UUID itemId = itemCancelledEvent.itemId();
        FailedItemRefund failedItemRefund = new FailedItemRefund(savedFailedRefund, itemId);
        failedItemRefundRepository.save(failedItemRefund);
    }

    // The common row every failed refund has; its kind row is saved next to it
    private FailedRefund saveFailedRefund(Payment paidPayment, int amount, Instant cancelledAt,
                                          boolean ignoreRefundDeadline){
        Instant failedAt = Instant.now(clock);
        FailedRefund failedRefund = new FailedRefund(paidPayment, amount, cancelledAt, ignoreRefundDeadline, failedAt);
        return failedRefundRepository.save(failedRefund);
    }
}
