package com.example.bookingserviceproject.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for confirming and paying for the cart. Nothing about the
 * booking itself is sent: what is booked, and the price, always come from the cart.
 *
 * @param card the card to pay with
 */
public record ReviewConfirmBooking(
        @NotNull(message = "Card details are required")
        @Valid
        @Schema(description = "The card to pay with. Never stored or logged")
        CardDetails card
) {}
