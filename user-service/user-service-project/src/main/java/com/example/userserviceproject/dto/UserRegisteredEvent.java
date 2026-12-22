package com.example.userserviceproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Event published by the auth-service (microservice) when a new user has registered.
 * Carries the data needed to create the user's profile in this service.
 *
 * @param userId      the unique id of the newly registered user
 * @param firstName   the user's first name
 * @param lastName    the user's last name
 * @param email       the user's email address
 * @param phoneNumber the user's phone number in international format, including the country calling code
 * @param permissionLevel The permission-level of the user
 */
@Schema(description = "A new user has registered in the auth-service. The user-service creates the user's profile")
public record UserRegisteredEvent(
        @Schema(description = "The id of the new user, the same as in the auth-service", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId,
        @Schema(description = "The first name", example = "Ola", requiredMode = Schema.RequiredMode.REQUIRED)
        String firstName,
        @Schema(description = "The last name", example = "Nordmann", requiredMode = Schema.RequiredMode.REQUIRED)
        String lastName,
        @Schema(description = "The permission-level of the user", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        int permissionLevel,
        @Schema(description = "The email address", example = "ola.nordmann@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @Schema(description = "The phone number in international format, including the country calling code", example = "+4791234567", requiredMode = Schema.RequiredMode.REQUIRED)
        String phoneNumber
) { }
