package com.example.authserviceproject.controller;

import com.example.authserviceproject.dto.Envelopes;
import com.example.authserviceproject.service.SignOutService;
import com.example.authserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for ending sessions
 */
@Tag(name = "Sign out")
@RestController
@RequestMapping("/api/auth")
public class SignOut {
    private final SignOutService service;

    /**
     * Creates the controller with the service that performs sign-out.
     *
     * @param service the service used to sign users out
     */
    public SignOut(SignOutService service){
        this.service = service;
    }

    /**
     * Signs the user out of the current session.
     *
     * @param req the incoming HTTP request
     * @param res the HTTP response, which the service may modify
     *            (e.g. to clear the session cookie)
     * @return a 200 response with the message returned by the service
     */
    @Operation(
            summary = "Sign out",
            description = """
                    **Access: Signed in.** Needs the `refreshToken` cookie set by sign-in, which the browser sends by itself.

                    Ends the session the `refreshToken` cookie belongs to, and removes the cookie. The user's other \
                    sessions are kept.

                    **No body.**

                    **Response key:** `message`.
                    """)
    @ApiResponse(responseCode = "200", description = "Signed out. The response removes the `refreshToken` cookie")
    @ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "No `refreshToken` cookie, or the refresh token has expired or is invalid")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The session was not found, e.g. it is already signed out")
    @PostMapping("/signout")
    public ResponseEntity<Envelopes.MessageResult> signOut(HttpServletRequest req, HttpServletResponse res){
        Envelopes.MessageResult result = service.signOutUser(req, res);
        return ClientResponse.ok(result);
    }

    /**
     * Signs the user out of all of their sessions.
     *
     * @param req the incoming HTTP request
     * @param res the HTTP response, which the service may modify
     *            (e.g. to clear the session cookie)
     * @return a 200 response with the message returned by the service
     */
    @Operation(
            summary = "Sign out of all sessions",
            description = """
                    **Access: Signed in.** Needs the `refreshToken` cookie set by sign-in, which the browser sends by itself.

                    Ends all sessions of the user the `refreshToken` cookie belongs to, on every device, and removes the \
                    cookie.

                    **No body.**

                    **Response key:** `message`.
                    """)
    @ApiResponse(responseCode = "200", description = "Signed out of all sessions. The response removes the `refreshToken` cookie")
    @ApiResponse(responseCode = "403", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "No `refreshToken` cookie, or the refresh token has expired or is invalid")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The user has no sessions")
    @PostMapping("/signout/sessions")
    public ResponseEntity<Envelopes.MessageResult> signOutAll(HttpServletRequest req, HttpServletResponse res){
        Envelopes.MessageResult result = service.signOutAll(req, res);
        return ClientResponse.ok(result);
    }
}
