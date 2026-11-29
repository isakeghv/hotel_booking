package com.example.paymentserviceproject.processor;

import com.example.paymentserviceproject.dto.request.CardDetails;
import com.example.paymentserviceproject.model.Payment;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

/**
 * The mock payment provider: the only place that "moves money". The test card
 * number decides the outcome. A real provider would replace this class.
 */
@Component
public class SimulatedCardProcessor {

    private static final String DECLINED_CARD_NUMBER = "4000000000000002";
    private static final String INSUFFICIENT_FUNDS_CARD_NUMBER = "4000000000009995";
    // Both give the same generic decline: a specific reason would tell a card tester more about the card
    private static final Set<String> DECLINING_CARD_NUMBERS = Set.of(DECLINED_CARD_NUMBER, INSUFFICIENT_FUNDS_CARD_NUMBER);
    private static final String SLOW_CARD_NUMBER = "4000000000000119";
    // Longer than the booking-service's read timeout (about 10 s), to test its timeout, retry and circuit breaker
    private static final Duration SLOW_CHARGE_DELAY = Duration.ofSeconds(15);

    /**
     * Charges the card. The slow test card waits 15 s ({@code SLOW_CHARGE_DELAY}), then
     * succeeds. The declining test cards are declined. Every other card succeeds.
     *
     * @param card a card that passed the card checks
     * @return whether the charge was approved or declined
     */
    public ChargeOutcome chargeCard(CardDetails card){
        String cardNumber = card.number();
        if (cardNumber.equals(SLOW_CARD_NUMBER)) simulateSlowProvider();
        if (DECLINING_CARD_NUMBERS.contains(cardNumber)) return ChargeOutcome.DECLINED;
        return ChargeOutcome.APPROVED;
    }

    /**
     * Refunds an amount of a payment. Used by every kind of refund, so it only
     * takes what any refund needs. A real provider refunds against the payment's
     * id; no card data is needed. Its errors (e.g. the provider cannot be reached)
     * would be thrown from here, so the event is retried.
     *
     * @param payment      the payment to refund
     * @param refundAmount the amount to give back, never more than the payment charged
     * @return whether the provider approved or declined the refund
     */
    public RefundOutcome refund(Payment payment, int refundAmount){
        // Placeholder for a real provider's refund call: the simulation always approves and moves no money
        return RefundOutcome.APPROVED;
    }

    private static void simulateSlowProvider(){
        try {
            Thread.sleep(SLOW_CHARGE_DELAY);
        } catch (InterruptedException ex){
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The simulated slow charge was interrupted", ex);
        }
    }
}
