package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.HeldPaymentLock;
import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.dto.charge.ChargeResult;
import com.example.paymentserviceproject.dto.request.CardDetails;
import com.example.paymentserviceproject.dto.request.ChargeRequest;
import com.example.paymentserviceproject.dto.response.Envelopes;
import com.example.paymentserviceproject.exception.CardDeclinedException;
import com.example.paymentserviceproject.exception.ConflictException;
import com.example.paymentserviceproject.mapper.PaymentMapper;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.processor.ChargeOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.CardRules;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

/**
 * Charges a booking, at most once per payment. Only one charge of a booking
 * runs at a time (the lock), and a booking whose latest payment was not
 * refunded is never charged again. A booking whose latest payment was refunded
 * as a whole can be charged again, as a new payment.
 * <p>
 * A charge is one transaction: the payment is inserted, the card is charged,
 * and the insert commits only if the card was approved. A declined card rolls
 * back, so a payment row exists only for a successful charge. The database
 * connection is held while the card is charged. The transaction commits before
 * the lock is released, so the next operation on the booking sees the payment.
 * <p>
 * Known limit: if the commit fails after the card was approved, the card is
 * charged without a payment row (see edgecase-notes.md, 2).
 */
@Service
public class ChargeService {

    private static final String PAYMENT_IN_PROGRESS = "Payment already in progress";
    private static final String PAID_WITH_DIFFERENT_AMOUNT = "This booking was already paid with a different amount";

    private final PaymentRepository paymentRepository;
    private final PaymentLock paymentLock;
    private final RefundedBookingService refundedBookingService;
    private final SimulatedCardProcessor cardProcessor;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    /**
     * @param paymentRepository      the payments
     * @param paymentLock            the per-booking lock
     * @param refundedBookingService tells whether a payment's booking was refunded
     * @param cardProcessor          the payment provider
     * @param transactionTemplate    runs a charge in one transaction
     * @param clock                  the clock every "now" is read from
     */
    public ChargeService(PaymentRepository paymentRepository, PaymentLock paymentLock,
                         RefundedBookingService refundedBookingService, SimulatedCardProcessor cardProcessor,
                         TransactionTemplate transactionTemplate, Clock clock){
        this.paymentRepository = paymentRepository;
        this.paymentLock = paymentLock;
        this.refundedBookingService = refundedBookingService;
        this.cardProcessor = cardProcessor;
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    /**
     * Charges the booking, or returns its latest payment if it was already paid
     * with the same amount and currency and not refunded.
     *
     * @param chargeRequest the booking, amount and card to charge
     * @return the payment, and whether it was charged now
     * @throws ConflictException     if a charge of the booking is running, or it was paid with another amount
     * @throws CardDeclinedException if the card was declined; nothing is stored
     * @throws com.example.paymentserviceproject.exception.InvalidCardException if the card fails a card check
     * @throws DataAccessException  if Redis or the database fails during a query; nothing was charged
     * @throws TransactionException if the transaction cannot start (nothing was charged) or its commit
     *                              fails (the card may already be charged; see edgecase-notes.md, 2)
     */
    public ChargeResult chargeBooking(ChargeRequest chargeRequest){
        UUID bookingId = chargeRequest.bookingId();
        HeldPaymentLock heldLock = paymentLock.tryAcquire(bookingId)
                .orElseThrow(() -> new ConflictException(PAYMENT_IN_PROGRESS));
        try {
            return transactionTemplate.execute(chargeTransaction -> chargeWhileLocked(chargeRequest));
        } finally {
            paymentLock.release(heldLock);
        }
    }

    /**
     * Decides whether the booking is charged now, while its lock is held and
     * inside the charge's transaction: charged if it has no payment yet or its
     * latest payment was refunded; otherwise the latest payment is repeated.
     *
     * @param chargeRequest the booking, amount and card to charge
     * @return the payment, and whether it was charged now
     */
    private ChargeResult chargeWhileLocked(ChargeRequest chargeRequest){
        UUID bookingId = chargeRequest.bookingId();
        Optional<Payment> latestPayment = paymentRepository.findFirstByBookingIdOrderByCreatedAtDesc(bookingId);
        if (latestPayment.isEmpty()) return chargeNewPayment(chargeRequest);
        Payment earlierPayment = latestPayment.orElseThrow();
        boolean isEarlierPaymentRefunded = refundedBookingService.isBookingRefunded(earlierPayment);
        // The booking's payment was refunded as a whole: paying again makes a new payment
        if (isEarlierPaymentRefunded) return chargeNewPayment(chargeRequest);
        return repeatEarlierPayment(earlierPayment, chargeRequest);
    }

    /**
     * Answers a repeated charge with the earlier payment, if it charged the same
     * amount and currency.
     *
     * @param earlierPayment the booking's latest payment, not refunded
     * @param chargeRequest  the repeated charge
     * @return the earlier payment, not charged now
     * @throws ConflictException if the earlier payment charged another amount or currency
     */
    private ChargeResult repeatEarlierPayment(Payment earlierPayment, ChargeRequest chargeRequest){
        boolean isSameCharge = earlierPayment.hasAmountAndCurrency(chargeRequest.amount(), chargeRequest.currency());
        if (!isSameCharge) throw new ConflictException(PAID_WITH_DIFFERENT_AMOUNT);
        Envelopes.PaymentResult earlierPaymentResult = PaymentMapper.toPaymentResult(earlierPayment);
        return ChargeResult.forEarlierCharge(earlierPaymentResult);
    }

    /**
     * Inserts the payment, then charges the card. The insert is flushed before
     * the card call, so a refused row means nothing is charged. A declined card
     * throws, which rolls the insert back.
     *
     * @param chargeRequest the booking, amount and card to charge
     * @return the new payment, charged now
     * @throws CardDeclinedException if the card was declined
     */
    private ChargeResult chargeNewPayment(ChargeRequest chargeRequest){
        CardDetails card = chargeRequest.card();
        YearMonth currentMonth = YearMonth.now(clock);
        CardRules.checkCardCanBeCharged(card, currentMonth);
        Payment newPayment = buildPayment(chargeRequest);
        Payment savedPayment = paymentRepository.saveAndFlush(newPayment);
        ChargeOutcome chargeOutcome = cardProcessor.chargeCard(card);
        // Thrown inside the transaction, so the payment row is rolled back
        if (chargeOutcome == ChargeOutcome.DECLINED) throw new CardDeclinedException();
        Envelopes.PaymentResult newPaymentResult = PaymentMapper.toPaymentResult(savedPayment);
        return ChargeResult.forNewCharge(newPaymentResult);
    }

    /**
     * @param chargeRequest the booking, amount and card to charge
     * @return the payment of the charge, started now
     */
    private Payment buildPayment(ChargeRequest chargeRequest){
        Instant chargeStartedAt = Instant.now(clock);
        String cardLastFourDigits = chargeRequest.card().lastFourDigits();
        return new Payment(chargeRequest.bookingId(), chargeRequest.userId(), chargeRequest.amount(),
                chargeRequest.currency(), cardLastFourDigits, chargeStartedAt);
    }
}
