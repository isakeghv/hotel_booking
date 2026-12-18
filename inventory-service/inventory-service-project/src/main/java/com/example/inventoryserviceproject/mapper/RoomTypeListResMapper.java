package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.dto.response.PrimaryImageInfo;
import com.example.inventoryserviceproject.dto.response.RoomTypeGuestResponse;
import com.example.inventoryserviceproject.dto.response.RoomTypeStaffResponse;
import com.example.inventoryserviceproject.model.ImageData;
import com.example.inventoryserviceproject.model.RoomType;
import com.example.inventoryserviceproject.utils.PriceUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Converts room types into the items of the guests' and the staff's lists of
 * room types.
 */
@Component
public class RoomTypeListResMapper {
    private final String imageBaseUrl;

    /**
     * Creates the mapper.
     *
     * @param imageBaseUrl base URL that image file names are appended to
     */
    public RoomTypeListResMapper(@Value("${image.base.url}") String imageBaseUrl){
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
    public RoomTypeGuestResponse toGuestResponse(RoomType roomType, int capacity, ImageData primaryImage){
        PrimaryImageInfo image = toPrimaryImage(primaryImage);

        return new RoomTypeGuestResponse(
                roomType.getRoomTypeId(),
                roomType.getName(),
                capacity,
                roomType.getRoomPrice(),
                image,
                PriceUtils.CURRENCY);
    }

    /**
     * Builds the response for one room type in the staff's list.
     *
     * @param roomType     the room type
     * @param capacity     how many people one room sleeps
     * @param primaryImage the room type's primary image, or null if it has none
     * @return the response object
     */
    public RoomTypeStaffResponse toStaffResponse(RoomType roomType, int capacity, ImageData primaryImage){
        PrimaryImageInfo image = toPrimaryImage(primaryImage);

        return new RoomTypeStaffResponse(
                roomType.getRoomTypeId(),
                roomType.getName(),
                capacity,
                roomType.getRoomPrice(),
                image,
                PriceUtils.CURRENCY,
                roomType.getIsActive());
    }

    /**
     * Builds the primary image with the full URL of its file.
     *
     * @param primaryImage the primary image, or null if the room type has none
     * @return the image, or null if there is none
     */
    private PrimaryImageInfo toPrimaryImage(ImageData primaryImage){
        if (primaryImage == null) return null;
        return new PrimaryImageInfo(imageBaseUrl + primaryImage.getFileName(), primaryImage.getAltText());
    }
}
