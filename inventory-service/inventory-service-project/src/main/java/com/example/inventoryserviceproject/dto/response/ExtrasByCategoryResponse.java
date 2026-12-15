package com.example.inventoryserviceproject.dto.response;

import com.example.inventoryserviceproject.model.Extra;

import java.util.List;
import java.util.UUID;

/**
 * The extras of one category, used to present the extras grouped.
 *
 * @param categoryId the id of the category
 * @param category   the name of the category
 * @param extras     the extras of the category, sorted by name
 */
public record ExtrasByCategoryResponse(UUID categoryId, String category, List<Extra> extras) {
}
