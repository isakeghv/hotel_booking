package com.example.userserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response record for user contact-information of single user.
 * @param firstName
 * @param lastName
 * @param email
 */
public record UserContactInfoResponse(
        @Schema(description = "The first name", example = "Ola")
        String firstName,
        @Schema(description = "The last name", example = "Nordmann")
        String lastName,
        @Schema(description = "The email address", example = "ola.nordmann@example.com")
        String email
) {
}
