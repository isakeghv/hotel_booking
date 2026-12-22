package com.example.authserviceproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Event published to Kafka when a new user has been registered.
 *
 * @param userId the unique id of the newly created user
 * @param firstName the user's first name
 * @param lastName the user's last name
 * @param email the user's email address
 * @param phoneNumber the user's phone number in international format, including the country calling code
 * @param permissionLevel the user's permission level: 0 customer, 1 employee, 2 manager, 3 owner
 */
@Schema(description = "A new user has signed up. The user-service creates the user's profile")
public record UserRegisteredEvent(
        @Schema(description = "The id of the new user, the same in all services", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID userId,
        @Schema(description = "The user's first name", example = "Kari", requiredMode = Schema.RequiredMode.REQUIRED)
        String firstName,
        @Schema(description = "The user's last name", example = "Nordmann", requiredMode = Schema.RequiredMode.REQUIRED)
        String lastName,
        @Schema(description = "The user's email address", example = "kari@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @Schema(description = "The user's phone number, in international format with the country calling code", example = "+4791234567", requiredMode = Schema.RequiredMode.REQUIRED)
        String phoneNumber,
        @Schema(description = "The user's permission level: 0 customer, 1 employee, 2 manager, 3 owner. Users who sign up are customers (0)", example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        int permissionLevel
) {}
