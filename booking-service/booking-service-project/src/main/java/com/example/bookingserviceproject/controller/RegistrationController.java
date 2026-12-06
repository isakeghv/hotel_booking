package com.example.bookingserviceproject.controller;

import com.example.bookingserviceproject.dto.response.Envelopes;
import com.example.bookingserviceproject.service.RegistrationService;
import com.example.bookingserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Registration")
@RestController
@RequestMapping("/api/booking")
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
    @Operation(
            summary = "Check a guest in",
            description = """
                    **Access: Staff.**

                    Marks a booked room as checked in. Allowed from the room's check-in time (15:00 on its first day) until the \
                    start of its check-out day, once, unless the room or its booking is cancelled.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The guest was checked in")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Room not found")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The booking or the room is cancelled, the room is already checked in, it is too early or too late, or the booking is being changed right now")
    @PatchMapping("/items/{itemId}/check-in")
    public ResponseEntity<Void> checkIn(
            @Parameter(description = "The id of the booked room (`items[].itemId` in the booking details)") @PathVariable UUID itemId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID staffId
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
    @Operation(
            summary = "Check a guest out",
            description = """
                    **Access: Staff.**

                    Marks a checked-in room as checked out, once, at any time after check-in.

                    **No body.**
                    """)
    @ApiResponse(responseCode = "204", description = "The guest was checked out")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id in the path is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Room not found")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room is not checked in, is already checked out, or the booking is being changed right now")
    @PatchMapping("/items/{itemId}/check-out")
    public ResponseEntity<Void> checkOut(
            @Parameter(description = "The id of the booked room (`items[].itemId` in the booking details)") @PathVariable UUID itemId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") UUID staffId
    ){
        registrationService.checkOut(itemId);
        return ClientResponse.noContent();
    }
}
