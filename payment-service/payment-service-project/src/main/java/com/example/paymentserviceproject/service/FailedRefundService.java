package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.event.BookingCancelledEvent;
import com.example.paymentserviceproject.model.FailedRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.model.RefundType;
import com.example.paymentserviceproject.repository.FailedRefundRepository;
import com.example.paymentserviceproject.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Records refund events that failed their last retry, so a later fallback can
 * find them. A different job from refunding.
 */
@Service
public class FailedRefundService {

    private static final Logger log = LoggerFactory.getLogger(FailedRefundService.class);

    private final PaymentRepository paymentRepository;
    private final FailedRefundRepository failedRefundRepository;
    private final Clock clock;

    /**
     * @param paymentRepository      the charge attempts
     * @param failedRefundRepository the failed refunds
     * @param clock                  the clock every "now" is read from
     */
    public FailedRefundService(PaymentRepository paymentRepository, FailedRefundRepository failedRefundRepository,
                               Clock clock){
        this.paymentRepository = paymentRepository;
        this.failedRefundRepository = failedRefundRepository;
        this.clock = clock;
    }

    /**
     * Records a booking's refund that failed its last retry, with the booking's
     * successful payment. A booking without one is not recorded: there was
     * nothing to refund.
     * <p>
     * A row means "the event did not finish processing", not "this amount is
     * owed": the amount is the event's, before the 48 h rule and the cap, and the
     * refund may already have been made (only its record failed). Anything that
     * acts on these rows must check {@code booking_refunds}, the refunded flag,
     * the 48 h rule and the cap again.
     *
     * @param bookingCancelledEvent the cancellation whose refund failed
     * @throws org.springframework.dao.DataAccessException if the database fails
     *         ({@code CannotCreateTransactionException} if it is down when a query starts)
     */
    public void recordFailedBookingRefund(BookingCancelledEvent bookingCancelledEvent){
        UUID bookingId = bookingCancelledEvent.bookingId();
        Optional<Payment> successfulPayment = paymentRepository.findByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS);
        if (successfulPayment.isEmpty()){
            log.warn("Failed refund of booking {} not recorded: the booking has no successful payment", bookingId);
            return;
        }
        Payment paidPayment = successfulPayment.orElseThrow();
        Instant failedAt = Instant.now(clock);
        FailedRefund failedRefund = new FailedRefund(bookingId, paidPayment, RefundType.BOOKING,
                bookingCancelledEvent.amount(), bookingCancelledEvent.cancelledAt(),
                bookingCancelledEvent.ignoreRefundDeadline(), failedAt);
        failedRefundRepository.save(failedRefund);
    }
}
