package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.example.inventoryserviceproject.dto.response.DescriptionResponse;
import com.example.inventoryserviceproject.dto.response.RoomTypeResponse;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Converts room type entities into {@link RoomTypeResponse} response objects.
 */
@Component
public class RoomTypeResMapper {
    private final String imageBaseUrl;
    private final DescriptionResMapper descriptionResMapper;

    /**
     * Creates the mapper.
     *
     * @param imageBaseUrl         base URL that image file names are appended to
     * @param descriptionResMapper mapper that builds the description responses
     */
    public RoomTypeResMapper(@Value("${image.base.url}") String imageBaseUrl, DescriptionResMapper descriptionResMapper) {
        this.imageBaseUrl = imageBaseUrl;
        this.descriptionResMapper = descriptionResMapper;
    }

    /**
     * Builds the response object for a room type.
     *
     * @param info     the room type entity
     * @param beds     the bed types used in the room type
     * @param roomBeds the links stating how many of each bed the room has
     * @param images     the images belonging to the room type, with the primary image first
     * @param includes   the extras included with the room type
     * @param extrasById the extras to show, by id. Included extras missing from it are left out
     * @param information  the descriptions of the room type, in the order to return them
     * @return the response object
     */
    public RoomTypeResponse toResponse(
            RoomType info,
            List<Bed> beds,
            List<RoomBed> roomBeds,
            List<ImageData> images,
            List<RoomIncludes> includes,
            Map<UUID, Extra> extrasById,
            List<RoomInformation> information
    ) {
        Map<UUID, Integer> amountByBedId = roomBeds.stream()
                .collect(Collectors.toMap(RoomBed::getBedId, RoomBed::getAmount, (a, b) -> a));

        List<RoomTypeResponse.BedInfo> bedInfos = beds.stream()
                .map(bed -> new RoomTypeResponse.BedInfo(
                        bed.getWidth(),
                        bed.getHeight(),
                        bed.getCapacity(),
                        bed.getName(),
                        amountByBedId.getOrDefault(bed.getBedId(), 0)))
                .toList();

        List<RoomTypeResponse.Image> imageInfos = images.stream()
                .map(img -> new RoomTypeResponse.Image(
                        img.getImageId(),
                        imageBaseUrl + img.getFileName(),
                        img.getImageText(),
                        img.getAltText(),
                        img.getIsPrimary()))
                .toList();

        // The amount is left out when it is not to be shown, e.g. "Breakfast" instead of "2 × Breakfast"
        List<RoomTypeResponse.IncludedExtra> includedExtras = includes.stream()
                .filter(include -> extrasById.containsKey(include.getExtraId()))
                .map(include -> new RoomTypeResponse.IncludedExtra(
                        include.getExtraId(),
                        extrasById.get(include.getExtraId()).getName(),
                        include.getShowAmount() ? include.getAmount() : null))
                .sorted(Comparator.comparing(RoomTypeResponse.IncludedExtra::name))
                .toList();

        List<DescriptionResponse> descriptions = information.stream()
                .map(descriptionResMapper::toResponse)
                .toList();

        return new RoomTypeResponse(
                info.getRoomTypeId(),
                info.getRoomPrice(),
                info.getName(),
                info.getCapacity(),
                bedInfos,
                imageInfos,
                includedExtras,
                descriptions);
    }
}