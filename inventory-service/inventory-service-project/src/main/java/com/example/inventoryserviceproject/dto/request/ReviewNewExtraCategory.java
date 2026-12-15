package com.example.inventoryserviceproject.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating a category of extras.
 *
 * @param category the name of the category, unique among the categories
 */
public record ReviewNewExtraCategory(
        @NotBlank(message = "Category name is required")
        @Size(min = 2, max = 50, message = "Length of the category's name must be between 2 and 50 characters long")
        String category
) {
    public ReviewNewExtraCategory {

        // TODO : Implement proper sanitation

        category = category == null ? null : category.trim();
    }
}
