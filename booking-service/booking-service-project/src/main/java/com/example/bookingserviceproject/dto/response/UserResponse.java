package com.example.bookingserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/**
 * The guest who booked, as shown to staff: enough to look the user up in the
 * user-service. The names and {@code isActive} are null if the user-service
 * could not be asked.
 *
 * @param userId    the id of the user, from the booking. Never null
 * @param firstName the user's first name, or null
 * @param lastName  the user's last name, or null
 * @param isActive  whether the user's account is active, or null
 */
public record UserResponse(
        @Schema(description = "The id of the user. Never null")
        UUID userId,
        @Schema(description = "The first name. Null if the user-service could not be asked, or does not know the user")
        String firstName,
        @Schema(description = "The last name. Null like firstName")
        String lastName,
        @Schema(description = "Whether the account is active. False if the user-service does not know the user, null if it could not be asked")
        Boolean isActive
) {}
