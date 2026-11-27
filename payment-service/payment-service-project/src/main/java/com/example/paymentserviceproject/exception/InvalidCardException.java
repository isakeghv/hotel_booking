package com.example.paymentserviceproject.exception;

/**
 * Thrown when a well-formed card fails a card check (CardRules). Results in a 400 response.
 */
public class InvalidCardException extends RuntimeException{
    // One message for every failed check, so the answer never says which part of the card was wrong
    private static final String INVALID_CARD_MESSAGE = "The card details are not valid";

    /**
     * Creates the exception with the generic message that is returned to the client.
     */
    public InvalidCardException() {super(INVALID_CARD_MESSAGE); }
}
