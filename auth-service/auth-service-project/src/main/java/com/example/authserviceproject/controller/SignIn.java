package com.example.authserviceproject.controller;

import com.example.authserviceproject.dto.Envelopes;
import com.example.authserviceproject.dto.ReviewSignin;
import com.example.authserviceproject.service.SignInService;
import com.example.authserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for signing users in
 */
@Tag(name = "Sign in")
@RestController
@RequestMapping("/api/auth")
public class SignIn {
    private final SignInService service;

    /**
     * Creates the controller with the service that performs sign-in.
     *
     * @param signInService the service used to authenticate users
     */
    public SignIn(SignInService signInService){
        this.service = signInService;
    }

    /**
     * Authenticates a user and starts a new session.
     *
     * @param req        the validated sign-in credentials from the request body
     * @param rawRequest the incoming HTTP request
     * @param res        the HTTP response, which the service may modify
     *                   (e.g. to set the refresh token cookie)
     * @return a 200 response containing the new access token under the key {@code accessToken}
     */
    @Operation(
            summary = "Sign in",
            description = """
                    **Access: Public.**

                    Checks the email and password, and starts a session that lasts **7 days**. Returns an access token \
                    valid for **15 minutes**, and sets the refresh token in the cookie `refreshToken` (HTTP-only, path \
                    `/auth`), which `GET /auth/refresh` uses for new access tokens.

                    If the request already carries a `refreshToken` cookie for a session that has not expired, the user \
                    is already signed in and gets 409. An expired or invalid cookie is removed, and the sign-in goes on.

                    **Response key:** `accessToken`.
                    """)
    @ApiResponse(responseCode = "200", description = "Signed in. The response sets the `refreshToken` cookie")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message. A body that is not valid JSON gives `{\"err\": \"...\"}`")
    @ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Invalid credentials: the password is wrong")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Invalid credentials: no active user has the email")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "Already signed in. Get a new access token with `GET /auth/refresh` instead")
    @PostMapping("/signin")
    public ResponseEntity<Envelopes.AccessTokenResult> signin(@Valid @RequestBody ReviewSignin req, HttpServletRequest rawRequest, HttpServletResponse res){
        Envelopes.AccessTokenResult result = service.signInUser(req, rawRequest, res);
        return ClientResponse.ok(result);
    }
}
