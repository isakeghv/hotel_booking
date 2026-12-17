package com.example.inventoryserviceproject.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

/**
 * The query of a request to price an extra for one person.
 *
 * @param nights the number of nights the extra is priced for
 */
public record ReviewExtraQuery(
        // Wrapper type so a missing value is null and caught by @NotNull, instead of silently becoming 0
        @NotNull(message = "Nights is required")
        @Range(min = 1, max = ReviewAvailabilityQuery.MAX_NIGHTS, message = "Nights must be between 1 and " + ReviewAvailabilityQuery.MAX_NIGHTS)
        @Schema(description = "The number of nights the extra is priced for, 1-" + ReviewAvailabilityQuery.MAX_NIGHTS, example = "3")
        Integer nights
) {}
