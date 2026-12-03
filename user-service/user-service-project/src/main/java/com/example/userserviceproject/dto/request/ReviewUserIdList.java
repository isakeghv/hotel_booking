package com.example.userserviceproject.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * validating request containing list of userId in body.
 * @param userIds List of UUID's.
 */
public record ReviewUserIdList(
        @NotNull(message = "userIds must be present")
        @Size(min = 1, max = 30, message = "Between 1 and 30 user ids must be given")
        @Schema(description = "The ids of the users to look up, 1-30", example = "[\"3fa85f64-5717-4562-b3fc-2c963f66afa6\"]")
        List<@NotNull(message = "userId id cannot be null") UUID> userIds
) {
}
