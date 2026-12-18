package com.example.inventoryserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * The primary image of a room type, as shown in the lists of room types.
 *
 * @param filePath the URL of the image file
 * @param altText  the text describing the image
 */
@Schema(description = "The primary image of a room type")
public record PrimaryImageInfo(
        @Schema(description = "URL of the image file", example = "/api/images/3fa85f64-5717-4562-b3fc-2c963f66afa6.png")
        String filePath,
        @Schema(description = "Alternative text describing the image", example = "Double room with a view of the sea")
        String altText
) {}
