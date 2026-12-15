package com.example.inventoryserviceproject.service;

import com.example.inventoryserviceproject.dto.request.ReviewNewExtra;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.exception.InternalServerException;
import com.example.inventoryserviceproject.exception.NotFoundException;
import com.example.inventoryserviceproject.model.Extra;
import com.example.inventoryserviceproject.repository.ExtraRepository;
import org.springframework.dao.DataAccessException;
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

    private final ExtraRepository extraRepository;

    /**
     * Creates the service with the repository it uses.
     *
     * @param extraRepository repository for extras
     */
    public ExtrasService(ExtraRepository extraRepository){
        this.extraRepository = extraRepository;
    }

    /**
     * Creates and stores a new extra.
     *
     * @param request the validated details of the new extra
     * @return the stored extra
     * @throws InternalServerException if the extra could not be saved
     */
    public Extra createNewExtra(ReviewNewExtra request){
        try{
            Extra extra = new Extra(request);
            extraRepository.save(extra);
            return extra;
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error. Failed to save new bed-type.");
        }
    }

    /**
     * Retrieves the extras the caller may see. Customers (permission level 0)
     * only get the active extras that can be added to a booking
     * ({@code addonPossible}), so they are never offered the others. Staff get
     * all extras, active and inactive. Returns an
     * empty list rather than failing when none exist.
     *
     * @param permissionLevel the caller's permission level, added by the API gateway
     * @return the response body with the extras, possibly empty
     */
    public Envelopes.ExtrasResult getAllExtras(int permissionLevel){
        // Always return List, even if empty -> not having items should not throw err for user
        List<Extra> extras = permissionLevel == CUSTOMER_PERMISSION_LEVEL
                ? extraRepository.findAllByAddonPossibleTrueAndIsActiveTrue()
                : extraRepository.findAll();

        return new Envelopes.ExtrasResult(extras);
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
