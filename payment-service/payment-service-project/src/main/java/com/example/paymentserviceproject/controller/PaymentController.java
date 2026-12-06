package com.example.paymentserviceproject.controller;

import com.example.paymentserviceproject.dto.request.ChargeRequest;
import com.example.paymentserviceproject.dto.response.Envelopes;
import com.example.paymentserviceproject.dto.charge.ChargeResult;
import com.example.paymentserviceproject.dto.response.ErrorMessageResponse;
import com.example.paymentserviceproject.dto.response.FieldErrorsResponse;
import com.example.paymentserviceproject.service.ChargeService;
import com.example.paymentserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Charges bookings. Internal only: called by the booking-service.
 */
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments")
public class PaymentController {

    private final ChargeService chargeService;

    /**
     * @param chargeService charges bookings
     */
    public PaymentController(ChargeService chargeService){
        this.chargeService = chargeService;
    }

    /**
     * Charges a booking, at most once.
     *
     * @param chargeRequest the booking, amount and card to charge
     * @return 201 with the new payment, or 200 with the earlier payment if the booking was already
     *         paid with the same amount
     */
    @Operation(
            summary = "Charge a booking",
            description = """
                    **Called by: the booking-service**, when a guest confirms and pays for their cart.

                    Charges the amount to the card, at most once per booking. The booking's latest payment decides:
                    - none, or refunded as a whole → the card is charged, as a new payment (**201**);
                    - the same amount and currency → that payment again, **no new charge** (**200**). This is how a \
                    retry after a timeout finds out that the first attempt went through;
                    - another amount or currency → **409**.

                    A charge keeps going even if the caller stopped waiting. A declined or invalid card stores nothing.

                    **Response key:** `payment`.
                    """)
    @ApiResponse(responseCode = "201", description = "The card was charged: a new payment")
    @ApiResponse(responseCode = "200", description = "The booking was already paid with the same amount and currency: the earlier payment, not charged again")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = FieldErrorsResponse.class)), description = "A field is missing or has the wrong format: `err` lists each invalid field. A card that fails a card check gives `{\"err\": \"The card details are not valid\"}`, and an unreadable body `{\"err\": \"...\"}`")
    @ApiResponse(responseCode = "402", content = @Content(schema = @Schema(implementation = ErrorMessageResponse.class)), description = "The card was declined, whatever the reason: `Your card was declined`. Nothing is stored")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = ErrorMessageResponse.class)), description = "A charge of this booking is still running (`Payment already in progress`), or the booking was already paid with a different amount")
    @ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorMessageResponse.class)), description = "Something unexpected went wrong")
    @ApiResponse(responseCode = "503", content = @Content(schema = @Schema(implementation = ErrorMessageResponse.class)), description = "The database or Redis is unavailable. Nothing was charged, except if the commit failed after the card was approved")
    @PostMapping
    public ResponseEntity<Envelopes.PaymentResult> chargeBooking(@Valid @RequestBody ChargeRequest chargeRequest){
        ChargeResult chargeResult = chargeService.chargeBooking(chargeRequest);
        Envelopes.PaymentResult paymentResult = chargeResult.paymentResult();
        if (chargeResult.isNewCharge()) return ClientResponse.created(paymentResult);
        return ClientResponse.ok(paymentResult);
    }
}
