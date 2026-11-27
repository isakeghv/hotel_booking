package com.example.paymentserviceproject.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

import static com.example.paymentserviceproject.dto.request.ValidationMessages.IS_NOT_VALID;
import static com.example.paymentserviceproject.dto.request.ValidationMessages.IS_REQUIRED;

/**
 * Request body for charging a booking. The booking is charged at most once,
 * however often the request is repeated. Only the shape of each field is
 * checked here.
 *
 * @param bookingId the booking to charge: the same on every retry of the same booking
 * @param userId    who pays
 * @param amount    the amount to charge, in whole units of the currency
 * @param currency  the currency of the amount
 * @param card      the card to charge
 */
public record ChargeRequest(
        @NotNull(message = IS_REQUIRED)
        UUID bookingId,

        @NotNull(message = IS_REQUIRED)
        UUID userId,

        // Wrapper type so a missing value is null and caught by @NotNull, instead of silently becoming 0
        @NotNull(message = IS_REQUIRED)
        @Positive(message = IS_NOT_VALID)
        Integer amount,

        @NotBlank(message = IS_REQUIRED)
        @Pattern(regexp = ChargeRequest.CURRENCY, message = IS_NOT_VALID)
        String currency,

        @NotNull(message = IS_REQUIRED)
        @Valid
        CardDetails card
) {
    // The only supported currency. Used as the @Pattern regexp, so it must stay plain letters
    static final String CURRENCY = "USD";
}
