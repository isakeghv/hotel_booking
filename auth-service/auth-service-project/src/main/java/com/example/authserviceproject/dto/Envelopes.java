package com.example.authserviceproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * The response bodies of the endpoints. Every response is an object with one
 * key, e.g. {@code {"accessToken": "..."}}. Each record here is one such body,
 * so the key and the content are typed, and Swagger shows the real structure.
 */
public final class Envelopes {

    private Envelopes(){}

    // ----- Tokens -----

    /** Body when an access token is returned. */
    public record AccessTokenResult(
            @Schema(description = "The access token: a JWT valid for 15 minutes, sent as `Authorization: Bearer <token>`",
                    example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI...")
            String accessToken) {}

    // ----- Sessions -----

    /** Body of the user's sessions. */
    public record SessionsResult(List<SessionSummary> sessions) {}

    // ----- Messages -----

    /** Body when the outcome is only a message. */
    public record MessageResult(
            @Schema(description = "A confirmation of what was done. Can be shown to users", example = "Request completed successfully")
            String message) {}

    // ----- Errors -----

    /** Body of an error. The message can be shown to users. */
    public record ErrorResult(
            @Schema(description = "What went wrong", example = "Invalid credentials")
            String err) {}

    /** Body when the input is invalid: one entry per invalid field. */
    public record ValidationErrorResult(List<FieldError> err) {}
}
