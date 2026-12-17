package com.example.inventoryserviceproject.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ReviewAvailabilityQuery(
        // Wrapper type so a missing value is null and caught by @NotNull, instead of silently becoming 0
        @NotNull(message = "Amount of rooms is required")
        @Range(min = 1, max = 10, message = "Amount of rooms must be between 1 and 10")
        @Schema(description = "Number of rooms to hold, 1-10. Use roomsToBook from the search", example = "2")
        Integer amount,

        @NotNull(message = "Number of guests is required")
        @Range(min = 1, max = 20, message = "Number of guests must be between 1 and 20")
        @Schema(description = "Number of guests staying in these rooms, 1-20. At least one per room, and at most the rooms' capacity", example = "3")
        Integer guests,

        @NotNull(message = "Check-in date is required, e.g. 2026-11-05")
        @FutureOrPresent(message = "Check-in date cannot be in the past")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "Check-in date (YYYY-MM-DD). Check-in is at 15:00", example = "2026-11-05")
        LocalDate from,

        @NotNull(message = "Check-out date is required, e.g. 2026-11-08")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "Check-out date (YYYY-MM-DD), after the check-in date. Check-out is at 12:00. At most 30 nights", example = "2026-11-08")
        LocalDate to
) {
        public static final int MAX_NIGHTS = 30;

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
         * Used by validation to limit the length of a stay, which also limits
         * the number of entries stored in the cache per request.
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
