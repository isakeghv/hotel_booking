package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.dto.response.AddableExtrasByCategoryResponse;
import com.example.inventoryserviceproject.dto.response.ExtraCategoryResponse;
import com.example.inventoryserviceproject.dto.response.ExtrasByCategoryResponse;
import com.example.inventoryserviceproject.model.Extra;
import com.example.inventoryserviceproject.model.ExtraCategory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Converts extras and their categories into response objects.
 */
@Component
public class ExtraResMapper {

    /**
     * Groups extras by their category. Only categories with at least one of
     * the given extras are included. The extras must be loaded with their
     * category, e.g. through an {@code @EntityGraph}, otherwise each access to
     * it runs an extra query.
     *
     * @param extras the extras, with their category loaded, in the order to keep within each category
     * @return one entry per category, sorted by category name
     */
    public List<ExtrasByCategoryResponse> toCategorizedResponse(List<Extra> extras){
        // LinkedHashMap keeps the extras' order (by name) within each category
        Map<UUID, List<Extra>> extrasByCategory = extras.stream()
                .collect(Collectors.groupingBy(Extra::getCategoryId, LinkedHashMap::new, Collectors.toList()));

        return extrasByCategory.values().stream()
                .map(this::toCategoryGroup)
                .sorted(Comparator.comparing(ExtrasByCategoryResponse::category))
                .toList();
    }

    /**
     * Groups the extras that can still be included in a room type or a variant
     * by their category, the same way as {@link #toCategorizedResponse}, with
     * only what is needed to choose one. The extras must be loaded with their category.
     *
     * @param extras the extras, with their category loaded, in the order to keep within each category
     * @return one entry per category, sorted by category name
     */
    public List<AddableExtrasByCategoryResponse> toAddableResponse(List<Extra> extras){
        List<ExtrasByCategoryResponse> groups = toCategorizedResponse(extras);
        return groups.stream()
                .map(this::toAddableGroup)
                .toList();
    }

    /**
     * Builds the response for a single category.
     *
     * @param category the category
     * @return the response object
     */
    public ExtraCategoryResponse toCategoryResponse(ExtraCategory category){
        return new ExtraCategoryResponse(category.getCategoryId(), category.getName());
    }

    /**
     * Builds the group of one category from its extras. The category is read
     * from the first extra, as all of them belong to it.
     *
     * @param categoryExtras the extras of one category, at least one
     * @return the category with its extras
     */
    private ExtrasByCategoryResponse toCategoryGroup(List<Extra> categoryExtras){
        ExtraCategory category = categoryExtras.getFirst().getCategory();
        return new ExtrasByCategoryResponse(category.getCategoryId(), category.getName(), categoryExtras);
    }

    /**
     * Converts a group of extras into the group of extras that can still be included.
     *
     * @param group the category with its extras
     * @return the category with the extras that can still be included
     */
    private AddableExtrasByCategoryResponse toAddableGroup(ExtrasByCategoryResponse group){
        List<AddableExtrasByCategoryResponse.AddableExtra> extras = group.extras().stream()
                .map(extra -> new AddableExtrasByCategoryResponse.AddableExtra(extra.getExtraId(), extra.getName(), extra.getAddonPossible()))
                .toList();

        return new AddableExtrasByCategoryResponse(group.categoryId(), group.category(), extras);
    }
}
