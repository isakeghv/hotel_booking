package com.example.bookingserviceproject.dto.request;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request body for adding rooms of one variant to the cart. The same limits
 * are checked by the inventory-service, but checking them here first gives
 * clearer errors and saves a call.
 *
 * @param variantId the id of the chosen variant
 * @param amount    the number of rooms, 1-10
 * @param guests    the number of guests staying in these rooms, at least one per room
 * @param from      the check-in date
 * @param to        the check-out date, after the check-in date
 */
public record ReviewAddRooms(
        @NotNull(message = "Variant id is required")
        @Schema(description = "The id of the chosen variant, from the inventory-service", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID variantId,

        // Wrapper type so a missing value is null and caught by @NotNull, instead of silently becoming 0
        @NotNull(message = "Amount of rooms is required")
        @Range(min = 1, max = 10, message = "Amount of rooms must be between 1 and 10")
        @Schema(description = "The number of rooms, 1-10", example = "2")
        Integer amount,
        // Wrapper type so a missing value is null and caught by @NotNull. There is no default
        @NotNull(message = "Number of guests is required")
        @Range(min = 1, max = 20, message = "Number of guests must be between 1 and 20")
        @Schema(description = "The number of guests staying in these rooms, 1-20. At least one per room. " +
                "The inventory-service checks that they fit in the rooms", example = "3")
        Integer guests,

        @NotNull(message = "Check-in date is required, e.g. 2026-11-05")
        @FutureOrPresent(message = "Check-in date cannot be in the past")
        @Schema(description = "The check-in date. Not in the past", example = "2026-12-05")
        LocalDate from,

        @NotNull(message = "Check-out date is required, e.g. 2026-11-08")
        @Schema(description = "The check-out date. After the check-in date, at most " + ReviewAddRooms.MAX_NIGHTS + " nights later", example = "2026-12-08")
        LocalDate to
) {
    public static final int MAX_NIGHTS = 30;

    /**
     * Used by validation to ensure the stay ends after it starts. Missing
     * values are left to {@link NotNull}.
     *
     * @return true if "to" is after "from", or if either is missing
     */
    @Hidden
    @AssertTrue(message = "Check-out date must be after the check-in date")
    public boolean isValidPeriod(){
        if (from == null || to == null) return true;
        return to.isAfter(from);
    }

    /**
     * Used by validation to ensure every room gets at least one guest.
     * Missing values are left to {@link NotNull}.
     *
     * @return true if there are at least as many guests as rooms, or if either is missing
     */
    @Hidden
    @AssertTrue(message = "There must be at least one guest per room")
    public boolean isGuestPerRoom(){
        if (guests == null || amount == null) return true;
        return guests >= amount;
    }

    /**
     * Used by validation to limit the length of a stay, the same limit as the
     * inventory-service.
     *
     * @return true if the stay is at most {@link #MAX_NIGHTS} nights, or if either date is missing
     */
    @Hidden
    @AssertTrue(message = "A stay cannot be longer than " + MAX_NIGHTS + " nights")
    public boolean isWithinMaxStay(){
        if (from == null || to == null) return true;
        return !to.isAfter(from.plusDays(MAX_NIGHTS));
    }
}
