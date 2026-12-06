package com.example.authserviceproject.controller;

import com.example.authserviceproject.dto.Envelopes;
import com.example.authserviceproject.dto.ReviewSignUp;
import com.example.authserviceproject.service.RegistrationService;
import com.example.authserviceproject.utils.ClientResponse;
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
 * REST controller for registering new users
 */
@Tag(name = "Sign up")
@RestController
@RequestMapping("/api/auth")
public class SignUp {
    private final RegistrationService service;

    /**
     * Creates the controller with the service that performs registration.
     *
     * @param service the service used to register new users
     */
    public SignUp(RegistrationService service){
        this.service = service;
    }

    /**
     * Registers a new user from the validated sign-up request.
     *
     * @param req the validated sign-up details from the request body
     * @return a 200 response with a message confirming the user was created
     */
    @Operation(
            summary = "Sign up",
            description = """
                    **Access: Public.**

                    Creates a new user with the customer level (0). The email can only be used by one user. \
                    The user is not signed in afterward: sign in with `POST /auth/signin`.

                    **Response key:** `message`.
                    """)
    @ApiResponse(responseCode = "200", description = "The user was created")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message. A body that is not valid JSON gives `{\"err\": \"...\"}`")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The email is already in use")
    @PostMapping("/signup")
    public ResponseEntity<Envelopes.MessageResult> signup(@Valid @RequestBody ReviewSignUp req){
        Envelopes.MessageResult result = service.registerUser(req);
        return ClientResponse.ok(result);
    }
}
