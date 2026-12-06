package com.example.authserviceproject.controller;

import com.example.authserviceproject.dto.Envelopes;
import com.example.authserviceproject.service.RefreshService;
import com.example.authserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for issuing new access tokens
 */
@Tag(name = "Sign in")
@RestController
@RequestMapping("/api/auth")
public class Refresh {
    private final RefreshService service;

    /**
     * Creates the controller with the service that issues access tokens.
     *
     * @param service the service used to create new access tokens
     */
    public Refresh(RefreshService service){
        this.service = service;
    }

    /**
     * Issues a new access token for the caller, based on the information in
     * the incoming request (e.g. the refresh token cookie).
     *
     * @param request the incoming HTTP request
     * @return a 200 response containing the new access token under the key
     *         {@code accessToken}
     */
    @Operation(
            summary = "Get a new access token",
            description = """
                    **Access: Public.** Needs the `refreshToken` cookie set by sign-in, which the browser sends by itself.

                    Returns a new access token, valid for **15 minutes**, for the same session. The session must not have \
                    expired, and the user must still be active. An expired session is ended, so the user has to sign in again.

                    **No body.**

                    **Response key:** `accessToken`.
                    """)
    @ApiResponse(responseCode = "200", description = "A new access token")
    @ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The sign-in or the session has expired. Sign in again")
    @ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The refresh token is invalid or malformed, or the account is inactive")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "No `refreshToken` cookie, or its session or user was not found")
    @GetMapping("/refresh")
    public ResponseEntity<Envelopes.AccessTokenResult> refresh(HttpServletRequest request){
        Envelopes.AccessTokenResult result = service.accessToken(request);
        return ClientResponse.ok(result);
    }
}
