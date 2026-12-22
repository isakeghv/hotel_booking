package com.example.userserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * A user as shown to staff in the list of users.
 *
 * @param firstName the user's first name
 * @param lastName  the user's last name
 * @param userId    the id of the user
 * @param role      the user's role: Customer, Employee, Manager or Owner
 * @param isActive  whether the account is active
 */
public record StaffUserResponse(
        @Schema(description = "The first name", example = "Ola")
        String firstName,
        @Schema(description = "The last name", example = "Nordmann")
        String lastName,
        @Schema(description = "The id of the user", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID userId,
        @Schema(description = "The role of the user", allowableValues = {"Customer", "Employee", "Manager", "Owner"}, example = "Customer")
        String role,
        @Schema(description = "Whether the account is active")
        boolean isActive
) {

}
