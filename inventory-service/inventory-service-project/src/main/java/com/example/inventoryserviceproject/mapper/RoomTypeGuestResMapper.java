package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.dto.response.RoomTypeGuestResponse;
import com.example.inventoryserviceproject.model.ImageData;
import com.example.inventoryserviceproject.model.RoomType;
import com.example.inventoryserviceproject.utils.PriceUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Converts a room type into a {@link RoomTypeGuestResponse}.
 */
@Component
public class RoomTypeGuestResMapper {
    private final String imageBaseUrl;

    /**
     * Creates the mapper.
     *
     * @param imageBaseUrl base URL that image file names are appended to
     */
    public RoomTypeGuestResMapper(@Value("${image.base.url}") String imageBaseUrl){
        this.imageBaseUrl = imageBaseUrl;
    }

    /**
     * Builds the response for one room type in the guests' list.
     *
     * @param roomType     the room type
     * @param capacity     how many people one room sleeps
     * @param primaryImage the room type's primary image, or null if it has none
     * @return the response object
     */
    public RoomTypeGuestResponse toResponse(RoomType roomType, int capacity, ImageData primaryImage){
        RoomTypeGuestResponse.PrimaryImage image = primaryImage == null
                ? null
                : new RoomTypeGuestResponse.PrimaryImage(imageBaseUrl + primaryImage.getFileName(), primaryImage.getAltText());

        return new RoomTypeGuestResponse(
                roomType.getRoomTypeId(),
                roomType.getName(),
                capacity,
                roomType.getRoomPrice(),
                image,
                PriceUtils.CURRENCY);
    }
}
