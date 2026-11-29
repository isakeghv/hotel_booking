package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.PaymentLock;
import com.example.paymentserviceproject.dto.charge.ChargeResult;
import com.example.paymentserviceproject.dto.request.CardDetails;
import com.example.paymentserviceproject.dto.request.ChargeRequest;
import com.example.paymentserviceproject.dto.response.Envelopes;
import com.example.paymentserviceproject.exception.CardDeclinedException;
import com.example.paymentserviceproject.exception.ConflictException;
import com.example.paymentserviceproject.mapper.PaymentMapper;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.PaymentStatus;
import com.example.paymentserviceproject.processor.ChargeOutcome;
import com.example.paymentserviceproject.processor.SimulatedCardProcessor;
import com.example.paymentserviceproject.repository.PaymentRepository;
import com.example.paymentserviceproject.utils.CardRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

/**
 * Charges a booking, at most once. Only one charge of a booking runs at a time
 * (the lock), and a booking that was paid is never charged again (the database).
 * <p>
 * Not one transaction on purpose: each save commits on its own, so the pending
 * payment is stored before the charge, and no database connection is held
 * while the charge runs. The charge keeps going if the caller stops waiting
 * (the request thread is not interrupted), so its outcome is always recorded.
 */
@Service
public class ChargeService {

    private static final Logger log = LoggerFactory.getLogger(ChargeService.class);
    private static final String PAYMENT_IN_PROGRESS = "Payment already in progress";
    private static final String PAID_WITH_DIFFERENT_AMOUNT = "This booking was already paid with a different amount";

    private final PaymentRepository paymentRepository;
    private final PaymentLock paymentLock;
    private final SimulatedCardProcessor cardProcessor;
    private final Clock clock;

    /**
     * @param paymentRepository the charge attempts
     * @param paymentLock       the per-booking lock
     * @param cardProcessor     the payment provider
     * @param clock             the clock every "now" is read from
     */
    public ChargeService(PaymentRepository paymentRepository, PaymentLock paymentLock,
                         SimulatedCardProcessor cardProcessor, Clock clock){
        this.paymentRepository = paymentRepository;
        this.paymentLock = paymentLock;
        this.cardProcessor = cardProcessor;
        this.clock = clock;
    }

    /**
     * Charges the booking, or returns its earlier payment if it was already paid
     * with the same amount and currency.
     *
     * @param chargeRequest the booking, amount and card to charge
     * @return the payment, and whether it was charged now
     * @throws ConflictException     if a charge of the booking is running, or it was paid with another amount
     * @throws CardDeclinedException if the card was declined
     * @throws com.example.paymentserviceproject.exception.InvalidCardException if the card fails a card check
     * @throws DataAccessException   if Redis or the database fails ({@code CannotCreateTransactionException}
     *                               if the database is down when a save starts); if it was the pending
     *                               payment, nothing was charged
     */
    public ChargeResult chargeBooking(ChargeRequest chargeRequest){
        UUID bookingId = chargeRequest.bookingId();
        String lockToken = paymentLock.tryAcquire(bookingId)
                .orElseThrow(() -> new ConflictException(PAYMENT_IN_PROGRESS));
        try {
            return chargeWhileLocked(chargeRequest);
        } finally {
            releaseLock(bookingId, lockToken);
        }
    }

    private ChargeResult chargeWhileLocked(ChargeRequest chargeRequest){
        Optional<Payment> earlierSuccessfulPayment =
                paymentRepository.findByBookingIdAndStatus(chargeRequest.bookingId(), PaymentStatus.SUCCESS);
        if (earlierSuccessfulPayment.isEmpty()) return chargeNewPayment(chargeRequest);
        Payment earlierPayment = earlierSuccessfulPayment.orElseThrow();
        return repeatEarlierPayment(earlierPayment, chargeRequest);
    }

    private ChargeResult repeatEarlierPayment(Payment earlierPayment, ChargeRequest chargeRequest){
        boolean isSameCharge = earlierPayment.hasAmountAndCurrency(chargeRequest.amount(), chargeRequest.currency());
        if (!isSameCharge) throw new ConflictException(PAID_WITH_DIFFERENT_AMOUNT);
        Envelopes.PaymentResult earlierPaymentResult = PaymentMapper.toPaymentResult(earlierPayment);
        return ChargeResult.forEarlierCharge(earlierPaymentResult);
    }

    private ChargeResult chargeNewPayment(ChargeRequest chargeRequest){
        CardDetails card = chargeRequest.card();
        YearMonth currentMonth = YearMonth.now(clock);
        CardRules.checkCardCanBeCharged(card, currentMonth);
        Payment savedPendingPayment = savePendingPayment(chargeRequest);
        ChargeOutcome chargeOutcome = cardProcessor.chargeCard(card);
        if (chargeOutcome == ChargeOutcome.DECLINED){
            recordDecline(savedPendingPayment);
            throw new CardDeclinedException();
        }
        return recordSuccess(savedPendingPayment);
    }

    private Payment savePendingPayment(ChargeRequest chargeRequest){
        Instant attemptStartedAt = Instant.now(clock);
        String cardLastFourDigits = chargeRequest.card().lastFourDigits();
        Payment pendingPayment = new Payment(chargeRequest.bookingId(), chargeRequest.userId(),
                chargeRequest.amount(), chargeRequest.currency(), cardLastFourDigits, attemptStartedAt);
        // Written at once, so a charge never happens without a record of it. If the database is down, nothing is charged
        return paymentRepository.saveAndFlush(pendingPayment);
    }

    private void recordDecline(Payment savedPendingPayment){
        savedPendingPayment.markFailed();
        paymentRepository.saveAndFlush(savedPendingPayment);
    }

    private ChargeResult recordSuccess(Payment savedPendingPayment){
        savedPendingPayment.markSucceeded();
        // saveAndFlush merges the detached payment and returns the managed copy. The partial unique index
        // refuses a second success for the booking (DataIntegrityViolationException, answered with 503)
        Payment recordedPayment = paymentRepository.saveAndFlush(savedPendingPayment);
        Envelopes.PaymentResult newPaymentResult = PaymentMapper.toPaymentResult(recordedPayment);
        return ChargeResult.forNewCharge(newPaymentResult);
    }

    private void releaseLock(UUID bookingId, String lockToken){
        try {
            paymentLock.release(bookingId, lockToken);
        } catch (DataAccessException ex){
            // The answer is already decided, and the lock expires by itself after its TTL
            log.warn("Could not release the payment lock for booking {}", bookingId, ex);
        }
    }
}
