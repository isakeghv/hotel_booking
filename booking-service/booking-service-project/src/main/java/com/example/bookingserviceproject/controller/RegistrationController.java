package com.example.bookingserviceproject.controller;

import com.example.bookingserviceproject.service.RegistrationService;
import com.example.bookingserviceproject.utils.ClientResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for checking guests in to and out of booked rooms. Only staff
 * (level 1-3) get here: access is checked by the gateway.
 */
@RestController
@RequestMapping("/booking")
public class RegistrationController {
    private final RegistrationService registrationService;

    /**
     * Creates the controller with the service it delegates to.
     *
     * @param registrationService service that registers guests checking in and out
     */
    public RegistrationController(RegistrationService registrationService){
        this.registrationService = registrationService;
    }

    /**
     * Checks the guest in to a booked room: from its check-in time until the
     * start of its check-out day, once, unless it or its booking is cancelled.
     *
     * @param itemId  the id of the room
     * @param staffId the staff member, from the gateway. Required, not stored
     * @return a 204 response without a body
     */
    @PatchMapping("/items/{itemId}/check-in")
    public ResponseEntity<Void> checkIn(
            @PathVariable UUID itemId,
            @RequestHeader("X-User-Id") UUID staffId
    ){
        registrationService.checkIn(itemId);
        return ClientResponse.noContent();
    }

    /**
     * Checks the guest out of a booked room, once, at any time after check-in.
     *
     * @param itemId  the id of the room
     * @param staffId the staff member, from the gateway. Required, not stored
     * @return a 204 response without a body
     */
    @PatchMapping("/items/{itemId}/check-out")
    public ResponseEntity<Void> checkOut(
            @PathVariable UUID itemId,
            @RequestHeader("X-User-Id") UUID staffId
    ){
        registrationService.checkOut(itemId);
        return ClientResponse.noContent();
    }
}
