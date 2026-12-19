package com.example.inventoryserviceproject.repository;

import com.example.inventoryserviceproject.model.Extra;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link Extra} entities. Filters that derived methods cannot
 * express are in {@link ExtraSpecifications}.
 */
public interface ExtraRepository extends JpaRepository<Extra, UUID>, JpaSpecificationExecutor<Extra> {
    /**
     * Finds the extras that match the filter, in the given order. Each extra's
     * category is fetched in the same query.
     *
     * @param spec the filter, see {@link ExtraSpecifications}
     * @param sort the order of the extras
     * @return the matching extras, or an empty list if there are none
     */
    @Override
    @EntityGraph(attributePaths = "category")
    List<Extra> findAll(Specification<Extra> spec, Sort sort);

    /**
     * Finds an extra by its id.
     *
     * @param extraId the id of the extra
     * @return the extra, or empty if none exists
     */
    Optional<Extra> findExtraByExtraId(UUID extraId);

    /**
     * Finds the extras that customers can add to a booking: active, and with
     * {@code addonPossible} set. Each extra's category is fetched in the same query.
     *
     * @return the active extras that can be added on, sorted by name, or an empty list if there are none
     */
    @EntityGraph(attributePaths = "category")
    List<Extra> findAllByAddonPossibleTrueAndIsActiveTrueOrderByNameAsc();

    /**
     * Finds all extras, active and inactive. Each extra's category is fetched
     * in the same query.
     *
     * @return the extras sorted by name, or an empty list if there are none
     */
    @EntityGraph(attributePaths = "category")
    List<Extra> findAllByOrderByNameAsc();
}
