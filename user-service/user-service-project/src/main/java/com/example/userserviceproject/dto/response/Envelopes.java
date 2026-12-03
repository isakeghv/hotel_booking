package com.example.userserviceproject.dto.response;

import com.example.userserviceproject.dto.FieldError;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * The response bodies of the endpoints, for the Swagger documentation. Every
 * response is an object with one key, e.g. {@code {"user": {...}}}. Each record
 * here is one such body, so Swagger shows the real structure.
 */
public final class Envelopes {

    private Envelopes(){}

    // ----- Users -----

    /** Body when the basic information of one user is returned. */
    public record BasicUserInfoResult(BasicUserInfoResponse user) {}

    /** Body when the contact information of one user is returned. */
    public record UserContactInfoResult(UserContactInfoResponse user) {}

    // ----- Errors -----

    /** Body of an error. */
    public record ErrorResult(
            @Schema(description = "What went wrong", example = "user not found")
            String err) {}

    /** Body when the input is invalid: one entry per invalid field. */
    public record ValidationErrorResult(List<FieldError> err) {}
}
