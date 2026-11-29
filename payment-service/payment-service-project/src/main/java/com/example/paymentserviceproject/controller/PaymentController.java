package com.example.paymentserviceproject.controller;

import com.example.paymentserviceproject.dto.request.ChargeRequest;
import com.example.paymentserviceproject.dto.response.Envelopes;
import com.example.paymentserviceproject.dto.charge.ChargeResult;
import com.example.paymentserviceproject.service.ChargeService;
import com.example.paymentserviceproject.utils.ClientResponse;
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
@RequestMapping("/payments")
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
    @PostMapping
    public ResponseEntity<Envelopes.PaymentResult> chargeBooking(@Valid @RequestBody ChargeRequest chargeRequest){
        ChargeResult chargeResult = chargeService.chargeBooking(chargeRequest);
        Envelopes.PaymentResult paymentResult = chargeResult.paymentResult();
        if (chargeResult.isNewCharge()) return ClientResponse.created(paymentResult);
        return ClientResponse.ok(paymentResult);
    }
}
