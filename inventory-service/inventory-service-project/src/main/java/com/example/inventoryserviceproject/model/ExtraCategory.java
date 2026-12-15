package com.example.inventoryserviceproject.model;

import com.example.inventoryserviceproject.dto.request.ReviewNewExtraCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Entity for a category of extras, e.g. "Food & drink", used to present the
 * extras grouped. Every extra belongs to exactly one category.
 */
@Entity
@Table(name = "extra_categories")
public class ExtraCategory {
    @Id
    private UUID categoryId;
    @Column(name = "category")
    private String name;

    /**
     * Creates an empty category. Required by JPA.
     */
    public ExtraCategory(){}

    /**
     * Creates a new category from a validated request, with a randomly generated id.
     *
     * @param request the validated details of the new category
     */
    public ExtraCategory(ReviewNewExtraCategory request){
        this.categoryId = UUID.randomUUID();
        this.name = request.category();
    }

    /**
     * @return the unique id of the category
     */
    public UUID getCategoryId() { return categoryId; }

    /**
     * @return the name of the category, unique among the categories
     */
    public String getName() { return name; }
}
