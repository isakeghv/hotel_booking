package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * Overview of a room type's variants, without prices: the room type once,
 * with all its variants, active and inactive.
 *
 * @param roomTypeId the id of the room type
 * @param name       the name of the room type
 * @param active     whether the room type is active
 * @param variants   the variants of the room type, sorted by name
 */
@Schema(description = "A room type with all its variants, without prices")
public record VariantOverviewResponse(
        @Schema(description = "Id of the room type")
        UUID roomTypeId,
        @Schema(description = "Name of the room type", example = "Double room")
        String name,
        @Schema(description = "Whether the room type is active")
        boolean active,
        @Schema(description = "All variants of the room type, active and inactive, sorted by name. Empty if it has none")
        List<VariantSummary> variants
) {
    /**
     * A single variant in the overview.
     *
     * @param variantId the id of the variant
     * @param name      the name of the variant
     * @param active    whether the variant is active
     */
    @Schema(description = "A variant of the room type")
    public record VariantSummary(
            @Schema(description = "Id of the variant")
            UUID variantId,
            @Schema(description = "Name of the variant", example = "With breakfast")
            String name,
            @Schema(description = "Whether the variant is active. Inactive variants are not offered to customers")
            boolean active
    ) {}
}
