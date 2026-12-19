package com.example.inventoryserviceproject.repository;

import com.example.inventoryserviceproject.model.Extra;
import com.example.inventoryserviceproject.model.RoomIncludes;
import com.example.inventoryserviceproject.model.VariantIncludes;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

/**
 * Filters for querying {@link Extra} entities with {@link ExtraRepository}.
 * Combined, they run as one query, so the database does the filtering. All
 * values are bound as query parameters.
 */
public final class ExtraSpecifications {

    /**
     * Not instantiable: holds only static filters.
     */
    private ExtraSpecifications(){}

    /**
     * Keeps only the extras that are active.
     *
     * @return the filter
     */
    public static Specification<Extra> isActive(){
        return (root, query, cb) -> cb.isTrue(root.get("isActive"));
    }

    /**
     * Keeps only the extras the room type does not include, through a
     * {@code NOT EXISTS} subquery on its includes.
     *
     * @param roomTypeId the id of the room type
     * @return the filter
     */
    public static Specification<Extra> notIncludedInRoomType(UUID roomTypeId){
        return (root, query, cb) -> {
            Subquery<Integer> included = query.subquery(Integer.class);
            Root<RoomIncludes> include = included.from(RoomIncludes.class);
            included.select(cb.literal(1))
                    .where(
                            cb.equal(include.get("id").get("roomTypeId"), roomTypeId),
                            cb.equal(include.get("id").get("extraId"), root.get("extraId")));

            return cb.not(cb.exists(included));
        };
    }

    /**
     * Keeps only the extras the variant does not include itself, through a
     * {@code NOT EXISTS} subquery on its includes. What the variant's room type
     * includes is filtered with {@link #notIncludedInRoomType}.
     *
     * @param variantId the id of the variant
     * @return the filter
     */
    public static Specification<Extra> notIncludedInVariant(UUID variantId){
        return (root, query, cb) -> {
            Subquery<Integer> included = query.subquery(Integer.class);
            Root<VariantIncludes> include = included.from(VariantIncludes.class);
            included.select(cb.literal(1))
                    .where(
                            cb.equal(include.get("id").get("variantId"), variantId),
                            cb.equal(include.get("id").get("extraId"), root.get("extraId")));

            return cb.not(cb.exists(included));
        };
    }
}
