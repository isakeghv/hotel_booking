package com.example.paymentserviceproject.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Range;

import static com.example.paymentserviceproject.dto.request.ValidationMessages.IS_NOT_VALID;
import static com.example.paymentserviceproject.dto.request.ValidationMessages.IS_REQUIRED;

/**
 * Card details for an online card payment. Only the shape of each field is
 * checked here: {@code CardRules} decides whether the card can be charged.
 * Card data is sensitive: it is never logged or stored, and
 * {@link #toString()} hides it.
 *
 * @param number      the card number, 12-19 digits
 * @param expiryMonth the expiry month, 1-12
 * @param expiryYear  the expiry year, four digits
 * @param cvc         the security code, 3-4 digits
 * @param holderName  the cardholder's name, as printed on the card
 */
public record CardDetails(
        @NotBlank(message = IS_REQUIRED)
        @Pattern(regexp = CardDetails.CARD_NUMBER_PATTERN, message = IS_NOT_VALID)
        @Schema(description = "The card number, 12-19 digits without spaces. Must pass the Luhn checksum and be Visa, Mastercard or American Express. Test cards decide the outcome (see the API description)", example = "4242424242424242")
        String number,

        // Wrapper types so a missing value is null and caught by @NotNull, instead of silently becoming 0
        @NotNull(message = IS_REQUIRED)
        @Range(min = CardDetails.FIRST_MONTH, max = CardDetails.LAST_MONTH, message = IS_NOT_VALID)
        @Schema(description = "The expiry month, 1-12", example = "12")
        Integer expiryMonth,

        @NotNull(message = IS_REQUIRED)
        @Range(min = CardDetails.EARLIEST_FOUR_DIGIT_YEAR, max = CardDetails.LATEST_FOUR_DIGIT_YEAR, message = IS_NOT_VALID)
        @Schema(description = "The expiry year, four digits. The card must not have expired", example = "2028")
        Integer expiryYear,

        @NotBlank(message = IS_REQUIRED)
        @Pattern(regexp = CardDetails.CVC_PATTERN, message = IS_NOT_VALID)
        @Schema(description = "The security code: 4 digits for American Express, otherwise 3", example = "123")
        String cvc,

        @NotBlank(message = IS_REQUIRED)
        @Size(max = CardDetails.HOLDER_NAME_MAX_LENGTH, message = IS_NOT_VALID)
        @Schema(description = "The cardholder's name, as printed on the card. At most 100 characters", example = "Kari Nordmann")
        String holderName
) {
    // 12 to 19 digits, without spaces
    static final String CARD_NUMBER_PATTERN = "\\d{12,19}";
    // 3 or 4 digits. Whether the length matches the card's brand is checked in CardRules
    static final String CVC_PATTERN = "\\d{3,4}";
    static final int FIRST_MONTH = 1;
    static final int LAST_MONTH = 12;
    // Only checks that the year has four digits. Whether the card has expired is checked in CardRules
    static final int EARLIEST_FOUR_DIGIT_YEAR = 1000;
    static final int LATEST_FOUR_DIGIT_YEAR = 9999;
    static final int HOLDER_NAME_MAX_LENGTH = 100;
    // The only part of the card number that may be stored
    static final int LAST_DIGITS_KEPT = 4;
    // Shown when the number is missing or too short to have four digits
    static final String UNKNOWN_LAST_FOUR_DIGITS = "????";

    /**
     * @return the last 4 digits of the card number, or "????" if the number is missing or
     *         shorter than 4 digits. Only a validated card gives real digits to store
     */
    public String lastFourDigits(){
        boolean hasFourDigits = number != null && number.length() >= LAST_DIGITS_KEPT;
        if (!hasFourDigits) return UNKNOWN_LAST_FOUR_DIGITS;
        int firstKeptDigitIndex = number.length() - LAST_DIGITS_KEPT;
        return number.substring(firstKeptDigitIndex);
    }

    /**
     * Hides the card data, so it never ends up in logs. A record prints every field by default.
     *
     * @return the card with everything but the last 4 digits hidden
     */
    @Override
    public String toString(){
        String visibleLastFourDigits = lastFourDigits();
        return "CardDetails[number=****" + visibleLastFourDigits + ", cvc=***, holderName=***]";
    }
}
