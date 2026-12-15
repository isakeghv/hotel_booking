package com.example.inventoryserviceproject.service;

import com.example.inventoryserviceproject.dto.request.ReviewNewExtraCategory;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.dto.response.ExtraCategoryResponse;
import com.example.inventoryserviceproject.exception.ConflictException;
import com.example.inventoryserviceproject.exception.InternalServerException;
import com.example.inventoryserviceproject.mapper.ExtraResMapper;
import com.example.inventoryserviceproject.model.ExtraCategory;
import com.example.inventoryserviceproject.repository.ExtraCategoryRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service containing the business logic for categories of extras. Every
 * extra belongs to a category, used to present the extras grouped.
 */
@Service
public class ExtraCategoryService {
    private final ExtraCategoryRepository extraCategoryRepository;
    private final ExtraResMapper extraResMapper;

    /**
     * Creates the service with the repository and mapper it uses.
     *
     * @param extraCategoryRepository repository for categories of extras
     * @param extraResMapper          mapper that builds the category responses
     */
    public ExtraCategoryService(ExtraCategoryRepository extraCategoryRepository, ExtraResMapper extraResMapper){
        this.extraCategoryRepository = extraCategoryRepository;
        this.extraResMapper = extraResMapper;
    }

    /**
     * Creates and stores a new category. Category names are unique.
     *
     * @param request the validated details of the new category
     * @return the response body with the stored category
     * @throws ConflictException       if a category with the name already exists
     * @throws InternalServerException if the category could not be saved
     */
    public Envelopes.CreatedExtraCategoryResult createCategory(ReviewNewExtraCategory request){
        boolean categoryExists = extraCategoryRepository.existsByName(request.category());
        if (categoryExists) throw new ConflictException("Category already exists");

        try {
            ExtraCategory category = new ExtraCategory(request);
            extraCategoryRepository.save(category);

            ExtraCategoryResponse categoryResponse = extraResMapper.toCategoryResponse(category);
            return new Envelopes.CreatedExtraCategoryResult(categoryResponse);
        } catch (DataIntegrityViolationException e){
            // Another request created a category with the same name at the same moment
            throw new ConflictException("Category already exists");
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error. Failed to save new category.");
        }
    }

    /**
     * Retrieves all categories, e.g. for staff to choose from when creating an extra.
     *
     * @return the response body with the categories sorted by name, possibly empty
     */
    public Envelopes.ExtraCategoriesResult getCategories(){
        List<ExtraCategory> categories = extraCategoryRepository.findAllByOrderByNameAsc();
        List<ExtraCategoryResponse> categoryResponses = categories.stream()
                .map(extraResMapper::toCategoryResponse)
                .toList();

        return new Envelopes.ExtraCategoriesResult(categoryResponses);
    }
}
