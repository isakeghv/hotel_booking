package com.example.paymentserviceproject.utils;

import com.example.paymentserviceproject.dto.request.CardDetails;
import com.example.paymentserviceproject.exception.InvalidCardException;

import java.time.YearMonth;
import java.util.List;

/**
 * Whether a well-formed card can be charged. Runs after {@code @Valid} has
 * checked each field's shape, and before anything is stored. Every failed check
 * gives the same answer, so it never reveals which part of the card was wrong.
 */
public final class CardRules {

    private static final String VISA_PREFIX = "4";
    private static final List<String> AMERICAN_EXPRESS_PREFIXES = List.of("34", "37");
    // The American Express and classic Mastercard prefixes
    private static final int SHORT_BRAND_PREFIX_LENGTH = 2;
    // The Mastercard 2-series prefix
    private static final int LONG_BRAND_PREFIX_LENGTH = 4;
    private static final int MASTERCARD_CLASSIC_FIRST = 51;
    private static final int MASTERCARD_CLASSIC_LAST = 55;
    private static final int MASTERCARD_2_SERIES_FIRST = 2221;
    private static final int MASTERCARD_2_SERIES_LAST = 2720;
    private static final int AMERICAN_EXPRESS_CVC_LENGTH = 4;
    private static final int STANDARD_CVC_LENGTH = 3;
    // A valid number's checksum is a multiple of 10
    private static final int LUHN_MODULUS = 10;
    private static final int HIGHEST_SINGLE_DIGIT = 9;
    // See doubleDigitForLuhn
    private static final int LUHN_DOUBLED_DIGIT_REDUCTION = 9;

    private CardRules(){}

    /**
     * Checks that the card can be charged: its number passes the Luhn checksum,
     * its security code has the length its brand requires, and it has not expired.
     *
     * @param card         a card that passed {@code @Valid}
     * @param currentMonth this month, from the injected {@code Clock}
     * @throws InvalidCardException if any check fails
     */
    public static void checkCardCanBeCharged(CardDetails card, YearMonth currentMonth){
        String cardNumber = card.number();
        CardBrand cardBrand = detectBrand(cardNumber);
        boolean isChargeableCard = passesLuhnChecksum(cardNumber)
                && hasCvcLengthForBrand(card.cvc(), cardBrand)
                && !isExpired(card.expiryMonth(), card.expiryYear(), currentMonth);
        if (!isChargeableCard) throw new InvalidCardException();
    }

    private static boolean passesLuhnChecksum(String cardNumber){
        int checksumSum = 0;
        // Luhn doubles every second digit, counted from the rightmost (check) digit,
        // which is not doubled
        boolean isDoubledPosition = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--){
            char digitCharacter = cardNumber.charAt(i);
            int digit = Character.getNumericValue(digitCharacter);
            int checksumDigit = isDoubledPosition ? doubleDigitForLuhn(digit) : digit;
            checksumSum += checksumDigit;
            isDoubledPosition = !isDoubledPosition;
        }
        return checksumSum % LUHN_MODULUS == 0;
    }

    private static int doubleDigitForLuhn(int digit){
        int doubledDigit = digit * 2;
        if (doubledDigit <= HIGHEST_SINGLE_DIGIT) return doubledDigit;
        // 10-18: subtracting 9 equals adding the two digits, e.g. 16 -> 1 + 6 = 7
        return doubledDigit - LUHN_DOUBLED_DIGIT_REDUCTION;
    }

    private static CardBrand detectBrand(String cardNumber){
        // @Valid has guaranteed 12-19 digits, so both prefixes exist and are numeric
        if (cardNumber.startsWith(VISA_PREFIX)) return CardBrand.VISA;

        String shortPrefix = cardNumber.substring(0, SHORT_BRAND_PREFIX_LENGTH);
        if (AMERICAN_EXPRESS_PREFIXES.contains(shortPrefix)) return CardBrand.AMERICAN_EXPRESS;

        int shortPrefixNumber = Integer.parseInt(shortPrefix);
        boolean isClassicMastercard = shortPrefixNumber >= MASTERCARD_CLASSIC_FIRST
                && shortPrefixNumber <= MASTERCARD_CLASSIC_LAST;
        if (isClassicMastercard) return CardBrand.MASTERCARD;

        String longPrefix = cardNumber.substring(0, LONG_BRAND_PREFIX_LENGTH);
        int longPrefixNumber = Integer.parseInt(longPrefix);
        boolean isTwoSeriesMastercard = longPrefixNumber >= MASTERCARD_2_SERIES_FIRST
                && longPrefixNumber <= MASTERCARD_2_SERIES_LAST;
        if (isTwoSeriesMastercard) return CardBrand.MASTERCARD;

        return CardBrand.UNKNOWN;
    }

    private static boolean hasCvcLengthForBrand(String cvc, CardBrand cardBrand){
        int requiredCvcLength = cardBrand == CardBrand.AMERICAN_EXPRESS
                ? AMERICAN_EXPRESS_CVC_LENGTH
                : STANDARD_CVC_LENGTH;
        return cvc.length() == requiredCvcLength;
    }

    private static boolean isExpired(int expiryMonth, int expiryYear, YearMonth currentMonth){
        // A card is valid until the end of its expiry month
        YearMonth lastValidMonth = YearMonth.of(expiryYear, expiryMonth);
        return lastValidMonth.isBefore(currentMonth);
    }

    // Only used for the security code check. Never stored
    private enum CardBrand {
        VISA,
        MASTERCARD,
        AMERICAN_EXPRESS,
        UNKNOWN
    }
}
