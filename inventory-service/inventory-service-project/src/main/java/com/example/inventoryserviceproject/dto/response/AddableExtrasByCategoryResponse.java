package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * The extras of one category that can still be included in a room type or a variant.
 *
 * @param categoryId the id of the category
 * @param category   the name of the category
 * @param extras     the extras of the category, sorted by name
 */
@Schema(description = "The extras of one category that can still be included")
public record AddableExtrasByCategoryResponse(
        @Schema(description = "Id of the category")
        UUID categoryId,
        @Schema(description = "Name of the category", example = "Food & drink")
        String category,
        @Schema(description = "The extras of the category, sorted by name")
        List<AddableExtra> extras
) {
    /**
     * An extra that can still be included.
     *
     * @param extraId       the id of the extra
     * @param name          the name of the extra
     * @param addonPossible whether guests can also buy the extra separately
     */
    public record AddableExtra(
            @Schema(description = "Id of the extra")
            UUID extraId,
            @Schema(description = "Name of the extra", example = "Breakfast")
            String name,
            @Schema(description = "Whether guests can also buy the extra separately. Does not affect whether it can be included")
            boolean addonPossible
    ) {}
}
