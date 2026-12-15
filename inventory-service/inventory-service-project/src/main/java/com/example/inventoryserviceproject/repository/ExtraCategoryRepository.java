package com.example.inventoryserviceproject.repository;

import com.example.inventoryserviceproject.model.ExtraCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link ExtraCategory} entities.
 */
public interface ExtraCategoryRepository extends JpaRepository<ExtraCategory, UUID> {

    /**
     * Checks whether a category with the given name exists.
     *
     * @param name the name of the category
     * @return true if such a category exists
     */
    boolean existsByName(String name);

    /**
     * Finds all categories.
     *
     * @return the categories sorted by name, or an empty list if there are none
     */
    List<ExtraCategory> findAllByOrderByNameAsc();
}
