package com.example.inventoryserviceproject.service;

import com.example.inventoryserviceproject.dto.request.ReviewNewExtra;
import com.example.inventoryserviceproject.dto.response.AddableExtrasByCategoryResponse;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.dto.response.ExtrasByCategoryResponse;
import com.example.inventoryserviceproject.exception.InternalServerException;
import com.example.inventoryserviceproject.exception.NotFoundException;
import com.example.inventoryserviceproject.mapper.ExtraResMapper;
import com.example.inventoryserviceproject.model.Extra;
import com.example.inventoryserviceproject.model.RoomTypeVariant;
import com.example.inventoryserviceproject.repository.ExtraCategoryRepository;
import com.example.inventoryserviceproject.repository.ExtraRepository;
import com.example.inventoryserviceproject.repository.ExtraSpecifications;
import com.example.inventoryserviceproject.repository.RoomTypesRepository;
import com.example.inventoryserviceproject.repository.VariantRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service containing the business logic for extras.
 */
@Service
public class ExtrasService {
    private static final int CUSTOMER_PERMISSION_LEVEL = 0;
    private static final Sort BY_NAME = Sort.by("name");

    private final ExtraRepository extraRepository;
    private final ExtraCategoryRepository extraCategoryRepository;
    private final ExtraResMapper extraResMapper;
    private final RoomTypesRepository roomTypesRepository;
    private final VariantRepository variantRepository;

    /**
     * Creates the service with the repositories and mapper it uses.
     *
     * @param extraRepository         repository for extras
     * @param extraCategoryRepository repository for categories of extras
     * @param extraResMapper          mapper that groups the extras by category
     * @param roomTypesRepository     repository for room types
     * @param variantRepository       repository for variants
     */
    public ExtrasService(
            ExtraRepository extraRepository,
            ExtraCategoryRepository extraCategoryRepository,
            ExtraResMapper extraResMapper,
            RoomTypesRepository roomTypesRepository,
            VariantRepository variantRepository
    ){
        this.extraRepository = extraRepository;
        this.extraCategoryRepository = extraCategoryRepository;
        this.extraResMapper = extraResMapper;
        this.roomTypesRepository = roomTypesRepository;
        this.variantRepository = variantRepository;
    }

    /**
     * Retrieves the active extras the room type does not include yet, so they
     * can be added to it. Extras that cannot be bought separately are included,
     * as they can still be included in a room type. The database does the
     * filtering, in one query.
     *
     * @param roomTypeId the id of the room type
     * @return the response body with the extras grouped by category, possibly empty
     * @throws NotFoundException if the room type does not exist
     */
    public Envelopes.AddableExtrasResult getAddableToRoomType(UUID roomTypeId){
        boolean roomTypeExists = roomTypesRepository.existsById(roomTypeId);
        if (!roomTypeExists) throw new NotFoundException("Room-type not found");

        Specification<Extra> notInRoomType = ExtraSpecifications.notIncludedInRoomType(roomTypeId);
        Specification<Extra> addable = ExtraSpecifications.isActive().and(notInRoomType);
        List<Extra> extras = extraRepository.findAll(addable, BY_NAME);

        List<AddableExtrasByCategoryResponse> extrasByCategory = extraResMapper.toAddableResponse(extras);
        return new Envelopes.AddableExtrasResult(extrasByCategory);
    }

    /**
     * Retrieves the active extras that neither the variant nor its room type
     * include yet, so they can be added to the variant. Extras that cannot be
     * bought separately are included, as they can still be included in a
     * variant. The database does the filtering, in one query.
     *
     * @param variantId the id of the variant
     * @return the response body with the extras grouped by category, possibly empty
     * @throws NotFoundException if the variant does not exist
     */
    public Envelopes.AddableExtrasResult getAddableToVariant(UUID variantId){
        RoomTypeVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new NotFoundException("Variant not found"));

        Specification<Extra> notInVariant = ExtraSpecifications.notIncludedInVariant(variantId);
        Specification<Extra> notInRoomType = ExtraSpecifications.notIncludedInRoomType(variant.getRoomTypeId());
        Specification<Extra> addable = ExtraSpecifications.isActive().and(notInVariant).and(notInRoomType);
        List<Extra> extras = extraRepository.findAll(addable, BY_NAME);

        List<AddableExtrasByCategoryResponse> extrasByCategory = extraResMapper.toAddableResponse(extras);
        return new Envelopes.AddableExtrasResult(extrasByCategory);
    }

    /**
     * Creates and stores a new extra in an existing category.
     *
     * @param request the validated details of the new extra
     * @return the response body with the stored extra
     * @throws NotFoundException       if the category does not exist
     * @throws InternalServerException if the extra could not be saved
     */
    public Envelopes.CreatedExtraResult createNewExtra(ReviewNewExtra request){
        boolean categoryExists = extraCategoryRepository.existsById(request.categoryId());
        if (!categoryExists) throw new NotFoundException("Category not found");

        try{
            Extra extra = new Extra(request);
            extraRepository.save(extra);
            return new Envelopes.CreatedExtraResult(extra);
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error. Failed to save new extra.");
        }
    }

    /**
     * Retrieves the extras the caller may see. Customers (permission level 0)
     * only get the active extras that can be added to a booking
     * ({@code addonPossible}), so they are never offered the others. Staff get
     * all extras, active and inactive. The extras are grouped by category:
     * categories sorted by name, extras sorted by name within each. A category
     * without any of the extras is left out. Returns an empty list rather than
     * failing when none exist.
     *
     * @param permissionLevel the caller's permission level, added by the API gateway
     * @return the response body with the extras grouped by category, possibly empty
     */
    public Envelopes.ExtrasResult getAllExtras(int permissionLevel){
        // Always return List, even if empty -> not having items should not throw err for user.
        // The category is joined in the same query (@EntityGraph)
        List<Extra> extras = permissionLevel == CUSTOMER_PERMISSION_LEVEL
                ? extraRepository.findAllByAddonPossibleTrueAndIsActiveTrueOrderByNameAsc()
                : extraRepository.findAllByOrderByNameAsc();

        List<ExtrasByCategoryResponse> extrasByCategory = extraResMapper.toCategorizedResponse(extras);
        return new Envelopes.ExtrasResult(extrasByCategory);
    }

    /**
     * Retrieves a single extra by its id.
     *
     * @param extraId the id of the extra
     * @return the extra
     * @throws NotFoundException if no extra has the given id
     */
    public Extra getExtraById(UUID extraId){
        Optional<Extra> extra = extraRepository.findById(extraId);
        if (extra.isEmpty()) throw new NotFoundException("Item not found");
        return extra.get();
    }
}
