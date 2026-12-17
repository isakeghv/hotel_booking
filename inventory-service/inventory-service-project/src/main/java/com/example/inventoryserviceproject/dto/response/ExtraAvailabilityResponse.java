package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/**
 * An extra priced for one person for a number of nights. Nothing is stored.
 *
 * @param currency the currency of all prices
 * @param extra    the extra, with its unit price
 * @param nights   the number of nights the price is for
 * @param total    the price for one person for the nights
 */
@Schema(description = "An extra priced for one person for a number of nights. Nothing is stored")
public record ExtraAvailabilityResponse(
        @Schema(description = "Currency of all prices", example = "USD")
        String currency,
        ExtraInfo extra,
        @Schema(description = "The number of nights the price is for", example = "3")
        int nights,
        @Schema(description = "Price of the extra for one person: unitPrice if priceFixed, otherwise unitPrice × nights. In USD", example = "90")
        int total
) {
    /**
     * The extra, with its price per unit. Per stay if fixed, otherwise per night.
     */
    public record ExtraInfo(UUID extraId, String name, int unitPrice, boolean priceFixed) {}
}
