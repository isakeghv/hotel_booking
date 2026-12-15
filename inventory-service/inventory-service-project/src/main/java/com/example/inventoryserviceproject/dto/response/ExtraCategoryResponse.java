package com.example.inventoryserviceproject.dto.response;

import java.util.UUID;

/**
 * A category of extras.
 *
 * @param categoryId the id of the category
 * @param category   the name of the category
 */
public record ExtraCategoryResponse(UUID categoryId, String category) {
}
