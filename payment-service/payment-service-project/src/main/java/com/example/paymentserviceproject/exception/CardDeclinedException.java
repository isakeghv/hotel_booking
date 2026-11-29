package com.example.paymentserviceproject.exception;

/**
 * Thrown when the card was declined by the payment provider. Results in a 402 response.
 */
public class CardDeclinedException extends RuntimeException{
    // Generic, whatever the reason, so the answer never reveals that a card is real
    private static final String CARD_DECLINED_MESSAGE = "Your card was declined";

    /**
     * Creates the exception with the generic message that is returned to the client.
     */
    public CardDeclinedException() {super(CARD_DECLINED_MESSAGE); }
}
