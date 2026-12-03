package com.example.userserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response record for basic information of single user.
 * @param firstName
 * @param lastName
 * @param userId
 * @param isActive
 */
public record BasicUserInfoResponse(
        @Schema(description = "The first name. Null if the user does not exist (only in `POST /users/basic`)", example = "Ola")
        String firstName,
        @Schema(description = "The last name. Null like firstName", example = "Nordmann")
        String lastName,
        @Schema(description = "The id of the user. Null like firstName")
        UUID userId,
        @Schema(description = "Whether the account is active. False if the user does not exist")
        boolean isActive
) {
}
