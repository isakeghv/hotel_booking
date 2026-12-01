package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.dto.event.BookingSaveFailedEvent;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.model.FailedAddonRefund;
import com.example.paymentserviceproject.model.FailedBookingRefund;
import com.example.paymentserviceproject.model.FailedItemRefund;
import com.example.paymentserviceproject.model.FailedRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.repository.FailedAddonRefundRepository;
import com.example.paymentserviceproject.repository.FailedBookingRefundRepository;
import com.example.paymentserviceproject.repository.FailedItemRefundRepository;
import com.example.paymentserviceproject.repository.FailedRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.RefundRules;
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
 * the amount is the event's (for a booking that could not be saved: what the
 * payment charged), before the 48 h rule and the cap, and the refund may already
 * have been made (only its record failed). Anything that acts on
 * these rows must check the refund tables, the refunded flags, the 48 h rule and
 * the cap again.
 */
@Service
public class FailedRefundService {

    private final PaymentRepository paymentRepository;
    private final FailedRefundRepository failedRefundRepository;
    private final FailedBookingRefundRepository failedBookingRefundRepository;
    private final FailedItemRefundRepository failedItemRefundRepository;
    private final FailedAddonRefundRepository failedAddonRefundRepository;
    private final Clock clock;

    /**
     * @param paymentRepository             the charge attempts
     * @param failedRefundRepository        the failed refunds
     * @param failedBookingRefundRepository the failed refunds of whole bookings
     * @param failedItemRefundRepository    the failed refunds of rooms
     * @param failedAddonRefundRepository   the failed refunds of extras
     * @param clock                         the clock every "now" is read from
     */
    public FailedRefundService(PaymentRepository paymentRepository, FailedRefundRepository failedRefundRepository,
                               FailedBookingRefundRepository failedBookingRefundRepository,
                               FailedItemRefundRepository failedItemRefundRepository,
                               FailedAddonRefundRepository failedAddonRefundRepository, Clock clock){
        this.paymentRepository = paymentRepository;
        this.failedRefundRepository = failedRefundRepository;
        this.failedBookingRefundRepository = failedBookingRefundRepository;
        this.failedItemRefundRepository = failedItemRefundRepository;
        this.failedAddonRefundRepository = failedAddonRefundRepository;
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
        Optional<Payment> successfulPayment = findSuccessfulPayment(bookingId);
        // No successful payment: there was nothing to refund, so nothing to record
        successfulPayment.ifPresent(paidPayment -> saveFailedBookingRefund(bookingCancelledEvent, paidPayment));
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
        Optional<Payment> successfulPayment = findSuccessfulPayment(bookingId);
        // No successful payment: there was nothing to refund, so nothing to record
        successfulPayment.ifPresent(paidPayment -> saveFailedItemRefund(itemCancelledEvent, paidPayment));
    }

    /**
     * Records an extra's refund that failed its last retry, with its booking's
     * successful payment. A booking without one is not recorded: there was
     * nothing to refund. Both rows are saved in one transaction: a failed refund
     * always has its kind.
     *
     * @param addonCancelledEvent the cancellation whose refund failed
     * @throws org.springframework.dao.DataAccessException if the database fails
     *         ({@code CannotCreateTransactionException} if it is down when a query starts)
     */
    @Transactional
    public void recordFailedAddonRefund(AddonCancelledEvent addonCancelledEvent){
        UUID bookingId = addonCancelledEvent.bookingId();
        Optional<Payment> successfulPayment = findSuccessfulPayment(bookingId);
        // No successful payment: there was nothing to refund, so nothing to record
        successfulPayment.ifPresent(paidPayment -> saveFailedAddonRefund(addonCancelledEvent, paidPayment));
    }

    /**
     * Records the refund of a booking that could not be saved after its payment,
     * when that refund failed its last retry, with the booking's successful
     * payment. A booking without one is not recorded: there was nothing to
     * refund. Recorded like a booking's failed refund (both rows in one
     * transaction): the refund asked for is what the payment charged, from the
     * time the save failed, with the deadline ignored.
     *
     * @param bookingSaveFailedEvent the failed save whose refund failed
     * @throws org.springframework.dao.DataAccessException if the database fails
     *         ({@code CannotCreateTransactionException} if it is down when a query starts)
     */
    @Transactional
    public void recordFailedUnsavedBookingRefund(BookingSaveFailedEvent bookingSaveFailedEvent){
        UUID bookingId = bookingSaveFailedEvent.bookingId();
        Optional<Payment> successfulPayment = findSuccessfulPayment(bookingId);
        // No successful payment: there was nothing to refund, so nothing to record
        successfulPayment.ifPresent(
                paidPayment -> saveFailedUnsavedBookingRefund(bookingSaveFailedEvent, paidPayment));
    }

    /**
     * @param bookingId the booking whose refund failed
     * @return the booking's successful payment, or empty if it has none (then there was nothing to refund)
     */
    private Optional<Payment> findSuccessfulPayment(UUID bookingId){
        return paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
    }

    /**
     * Saves the common row and the booking's kind row.
     *
     * @param bookingCancelledEvent the cancellation whose refund failed
     * @param paidPayment           the booking's successful payment
     */
    private void saveFailedBookingRefund(BookingCancelledEvent bookingCancelledEvent, Payment paidPayment){
        FailedRefund savedFailedRefund = saveFailedRefund(paidPayment, bookingCancelledEvent.amount(),
                bookingCancelledEvent.cancelledAt(), bookingCancelledEvent.ignoreRefundDeadline());
        UUID bookingId = bookingCancelledEvent.bookingId();
        FailedBookingRefund failedBookingRefund = new FailedBookingRefund(savedFailedRefund, bookingId);
        failedBookingRefundRepository.save(failedBookingRefund);
    }

    /**
     * Saves the common row and the room's kind row.
     *
     * @param itemCancelledEvent the cancellation whose refund failed
     * @param paidPayment        the booking's successful payment
     */
    private void saveFailedItemRefund(ItemCancelledEvent itemCancelledEvent, Payment paidPayment){
        FailedRefund savedFailedRefund = saveFailedRefund(paidPayment, itemCancelledEvent.amount(),
                itemCancelledEvent.cancelledAt(), itemCancelledEvent.ignoreRefundDeadline());
        UUID itemId = itemCancelledEvent.itemId();
        FailedItemRefund failedItemRefund = new FailedItemRefund(savedFailedRefund, itemId);
        failedItemRefundRepository.save(failedItemRefund);
    }

    /**
     * Saves the common row and the extra's kind row.
     *
     * @param addonCancelledEvent the cancellation whose refund failed
     * @param paidPayment         the booking's successful payment
     */
    private void saveFailedAddonRefund(AddonCancelledEvent addonCancelledEvent, Payment paidPayment){
        FailedRefund savedFailedRefund = saveFailedRefund(paidPayment, addonCancelledEvent.amount(),
                addonCancelledEvent.cancelledAt(), addonCancelledEvent.ignoreRefundDeadline());
        UUID addonId = addonCancelledEvent.addonId();
        FailedAddonRefund failedAddonRefund = new FailedAddonRefund(savedFailedRefund, addonId);
        failedAddonRefundRepository.save(failedAddonRefund);
    }

    /**
     * Saves the common row and the booking's kind row for an unsaved booking's
     * failed refund. The event's amount is not used: the refund asked for is
     * what the payment charged.
     *
     * @param bookingSaveFailedEvent the failed save whose refund failed
     * @param paidPayment            the booking's successful payment
     */
    private void saveFailedUnsavedBookingRefund(BookingSaveFailedEvent bookingSaveFailedEvent, Payment paidPayment){
        int chargedAmount = paidPayment.getAmount();
        Instant saveFailedAt = bookingSaveFailedEvent.failedAt();
        FailedRefund savedFailedRefund = saveFailedRefund(paidPayment, chargedAmount, saveFailedAt,
                RefundRules.IS_DEADLINE_IGNORED_FOR_UNSAVED_BOOKING);
        UUID bookingId = bookingSaveFailedEvent.bookingId();
        FailedBookingRefund failedBookingRefund = new FailedBookingRefund(savedFailedRefund, bookingId);
        failedBookingRefundRepository.save(failedBookingRefund);
    }

    /**
     * Saves the common row every failed refund has; its kind row is saved next to
     * it, in the same transaction.
     *
     * @param paidPayment          the booking's successful payment
     * @param amount               the refund that was asked for
     * @param cancelledAt          when it was cancelled, or when the booking's save failed
     * @param ignoreRefundDeadline whether the 48 h rule is ignored (staff asked, or the booking could not be saved)
     * @return the saved row, which the kind row takes its id from
     */
    private FailedRefund saveFailedRefund(Payment paidPayment, int amount, Instant cancelledAt,
                                          boolean ignoreRefundDeadline){
        Instant failedAt = Instant.now(clock);
        FailedRefund failedRefund = new FailedRefund(paidPayment, amount, cancelledAt, ignoreRefundDeadline, failedAt);
        return failedRefundRepository.save(failedRefund);
    }
}
