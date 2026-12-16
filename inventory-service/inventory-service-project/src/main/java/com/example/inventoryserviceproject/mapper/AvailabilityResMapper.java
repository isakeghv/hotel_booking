package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.cache.CartItem;
import com.example.inventoryserviceproject.dto.response.AvailabilityResponse;
import com.example.inventoryserviceproject.model.Extra;
import com.example.inventoryserviceproject.model.ExtraCategory;
import com.example.inventoryserviceproject.model.RoomType;
import com.example.inventoryserviceproject.model.RoomTypeVariant;
import com.example.inventoryserviceproject.utils.PriceUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Converts the rooms reserved by one request into an {@link AvailabilityResponse}.
 */
@Component
public class AvailabilityResMapper {

    /**
     * Builds the response for the rooms reserved by one request. Only contains
     * the prices of what was reserved, not the rest of the user's cart.
     *
     * @param variant     the chosen variant, with its room type loaded
     * @param items       the reserved rooms, all for the same variant and dates
     * @param nights      the number of nights
     * @param expiresAt   when the reservation expires
     * @param addonExtras the extras that can still be added, with their category loaded, sorted by name
     * @return the response object
     */
    public AvailabilityResponse toResponse(RoomTypeVariant variant, List<CartItem> items, int nights, Instant expiresAt, List<Extra> addonExtras){
        RoomType roomType = variant.getRoomType();
        CartItem first = items.getFirst();

        List<AvailabilityResponse.RoomInfo> rooms = items.stream()
                .map(item -> new AvailabilityResponse.RoomInfo(item.itemId(), item.roomNumber(), item.total()))
                .toList();

        AvailabilityResponse.RoomTypeInfo roomTypeInfo = new AvailabilityResponse.RoomTypeInfo(roomType.getRoomTypeId(), roomType.getName(), first.roomPricePerNight());
        AvailabilityResponse.VariantInfo variantInfo = new AvailabilityResponse.VariantInfo(variant.getVariantId(), variant.getVariantName(), first.variantPrice(), first.variantPriceFixed());
        int total = items.stream().mapToInt(CartItem::total).sum();
        List<AvailabilityResponse.AddonCategory> addons = toAddonCategories(addonExtras, nights);

        return new AvailabilityResponse(
                PriceUtils.CURRENCY,
                expiresAt,
                first.from(),
                first.to(),
                nights,
                roomTypeInfo,
                variantInfo,
                rooms,
                total,
                addons);
    }

    /**
     * Groups the extras that can be added by category, each priced for the
     * stay. Only categories with at least one of the extras are included.
     *
     * @param addonExtras the extras, with their category loaded, sorted by name
     * @param nights      the number of nights the extras are priced for
     * @return one entry per category, sorted by category name, with the extras in the given order
     */
    private List<AvailabilityResponse.AddonCategory> toAddonCategories(List<Extra> addonExtras, int nights){
        // LinkedHashMap keeps the extras' order (by name) within each category
        Map<UUID, List<Extra>> extrasByCategory = addonExtras.stream()
                .collect(Collectors.groupingBy(Extra::getCategoryId, LinkedHashMap::new, Collectors.toList()));

        return extrasByCategory.values().stream()
                .map(categoryExtras -> toAddonCategory(categoryExtras, nights))
                .sorted(Comparator.comparing(AvailabilityResponse.AddonCategory::category))
                .toList();
    }

    /**
     * Builds the group of one category from its extras. The category is read
     * from the first extra, as all of them belong to it.
     *
     * @param categoryExtras the extras of one category, at least one
     * @param nights         the number of nights the extras are priced for
     * @return the category with its priced extras
     */
    private AvailabilityResponse.AddonCategory toAddonCategory(List<Extra> categoryExtras, int nights){
        ExtraCategory category = categoryExtras.getFirst().getCategory();
        List<AvailabilityResponse.Addon> addons = categoryExtras.stream()
                .map(extra -> toAddon(extra, nights))
                .toList();

        return new AvailabilityResponse.AddonCategory(category.getCategoryId(), category.getName(), addons);
    }

    /**
     * Builds a single extra that can be added, with the price of one unit for the stay.
     *
     * @param extra  the extra
     * @param nights the number of nights the extra is priced for
     * @return the priced extra
     */
    private AvailabilityResponse.Addon toAddon(Extra extra, int nights){
        int total = PriceUtils.extraTotal(extra.getPrice(), extra.getIsPriceFixed(), 1, nights);

        return new AvailabilityResponse.Addon(
                extra.getExtraId(),
                extra.getName(),
                extra.getPrice(),
                extra.getAddonPossible(),
                extra.getIsActive(),
                extra.getIsPriceFixed(),
                total);
    }
}
