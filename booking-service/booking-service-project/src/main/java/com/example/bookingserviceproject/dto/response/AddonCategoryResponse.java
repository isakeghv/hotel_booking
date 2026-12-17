package com.example.bookingserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * The extras of one category that can be added to the rooms just added to
 * the cart. Each is priced for one person for the rooms' stay.
 *
 * @param categoryId the id of the category
 * @param category   the name of the category
 * @param extras     the extras of the category, sorted by name
 */
@Schema(description = "The extras of one category that can be added to the rooms just added")
public record AddonCategoryResponse(
        UUID categoryId,
        @Schema(description = "The name of the category", example = "Food")
        String category,
        List<Extra> extras
) {
    /**
     * An extra that can be added.
     *
     * @param extraId      the id of the extra, used to add it
     * @param name         the name of the extra
     * @param price        the price for one person: per stay if fixed, otherwise per night
     * @param isPriceFixed true if the price is per stay, false if per night
     * @param total        the price for one person for the stay
     */
    @Schema(description = "An extra that can be added")
    public record Extra(
            UUID extraId,
            @Schema(description = "The name of the extra", example = "Breakfast")
            String name,
            @Schema(description = "The price for one person: per stay if isPriceFixed, otherwise per night", example = "30")
            int price,
            boolean isPriceFixed,
            @Schema(description = "The price for one person for the stay. Adding it charges this for each guest in each room", example = "90")
            int total
    ) {}
}
