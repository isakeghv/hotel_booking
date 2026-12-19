package com.example.inventoryserviceproject.controller;

import com.example.inventoryserviceproject.dto.request.ReviewNewExtra;
import com.example.inventoryserviceproject.dto.request.ReviewNewExtraCategory;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.service.ExtraCategoryService;
import com.example.inventoryserviceproject.service.ExtrasService;
import com.example.inventoryserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing extras, the add-on items that can be
 * offered together with a room.
 */
@Tag(name = "Extras")
@RestController
@RequestMapping("/api/inventory")
public class ExtrasController {
    private final ExtrasService extrasService;
    private final ExtraCategoryService extraCategoryService;

    /**
     * Creates the controller with the services it delegates to.
     *
     * @param extrasService        service containing the extras business logic
     * @param extraCategoryService service containing the business logic for categories of extras
     */
    public ExtrasController(ExtrasService extrasService, ExtraCategoryService extraCategoryService){
        this.extrasService = extrasService;
        this.extraCategoryService = extraCategoryService;
    }

    /**
     * Adds a new extra to the inventory.
     *
     * @param request the validated details of the new extra
     * @return a response with the created extra
     */
    @Operation(
            summary = "Create an extra",
            description = """
                    **Access: Manager.**

                    Adds an extra, e.g. breakfast. `addonPossible` decides whether customers can buy it separately, \
                    or only get it included in rooms. `isPriceFixed` decides whether the price is per stay or per night. \
                    `categoryId` is required: get the categories from `GET /api/inventory/extras/categories`.

                    **Response key:** `extra`.
                    """)
    @ApiResponse(responseCode = "201", description = "The created extra")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The category does not exist")
    @PostMapping("/extras")
    public ResponseEntity<Envelopes.CreatedExtraResult> createExtraController(@Valid @RequestBody ReviewNewExtra request){
        Envelopes.CreatedExtraResult newExtra = extrasService.createNewExtra(request);
        return ClientResponse.created(newExtra);
    }

    /**
     * Creates a new category of extras.
     *
     * @param request the validated name of the new category
     * @return a response with the created category
     */
    @PostMapping("/extras/categories")
    public ResponseEntity<Envelopes.CreatedExtraCategoryResult> createCategory(@Valid @RequestBody ReviewNewExtraCategory request){
        Envelopes.CreatedExtraCategoryResult category = extraCategoryService.createCategory(request);
        return ClientResponse.created(category);
    }

    /**
     * Retrieves all categories of extras, e.g. for staff to choose from when
     * creating an extra.
     *
     * @return a response with the categories, sorted by name
     */
    @GetMapping("/extras/categories")
    public ResponseEntity<Envelopes.ExtraCategoriesResult> getCategories(){
        Envelopes.ExtraCategoriesResult categories = extraCategoryService.getCategories();
        return ClientResponse.ok(categories);
    }

    /**
     * Retrieves the extras the caller may see. Customers only get the active
     * extras that can be added to a booking; staff get all extras.
     *
     * @param permissionLevel the caller's permission level, added by the API gateway
     * @return a response containing the list of extras
     */
    @Operation(
            summary = "List extras",
            description = """
                    **Access: Signed in.**

                    Customers (permission level 0) only get the active extras that can be added to a booking \
                    (`addonPossible: true`). Staff get all extras, active and inactive.

                    The extras are grouped by category: `[{ categoryId, category, extras: [...] }]`. Categories are \
                    sorted by name, extras by name within each. A category without any extras to show is left out.

                    **Response key:** `extras`.
                    """)
    @ApiResponse(responseCode = "200", description = "The extras the caller may see")
    @GetMapping("/extras")
    public ResponseEntity<Envelopes.ExtrasResult> getAllExtras(
            @Parameter(description = "The caller's permission level, added by the API gateway") @RequestHeader("X-Permission-Level") int permissionLevel
    ){
        Envelopes.ExtrasResult extras = extrasService.getAllExtras(permissionLevel);
        return ClientResponse.ok(extras);
    }

    /**
     * Retrieves the extras that can still be included in a room type.
     *
     * @param roomTypeId the id of the room type
     * @return a response with the extras grouped by category
     */
    @Operation(
            summary = "List extras that can be included in a room type",
            description = """
                    **Access: Manager.**

                    Lists the active extras the room type does not include yet, for choosing one to include. \
                    Extras that cannot be bought separately (`addonPossible: false`) are listed too.

                    The extras are grouped by category: `[{ categoryId, category, extras: [...] }]`. Categories are \
                    sorted by name, extras by name within each. A category without any extras to show is left out.

                    **Response key:** `extras`.
                    """)
    @ApiResponse(responseCode = "200", description = "The extras that can be included. Empty if there are none")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room type does not exist")
    @GetMapping("/roomtypes/{roomTypeId}/extras/addable")
    public ResponseEntity<Envelopes.AddableExtrasResult> getAddableToRoomType(@PathVariable UUID roomTypeId){
        Envelopes.AddableExtrasResult extras = extrasService.getAddableToRoomType(roomTypeId);
        return ClientResponse.ok(extras);
    }

    /**
     * Retrieves the extras that can still be included in a variant.
     *
     * @param variantId the id of the variant
     * @return a response with the extras grouped by category
     */
    @Operation(
            summary = "List extras that can be included in a variant",
            description = """
                    **Access: Manager.**

                    Lists the active extras that neither the variant nor its room type include yet, for choosing \
                    one to include in the variant. Extras that cannot be bought separately (`addonPossible: false`) \
                    are listed too.

                    The extras are grouped by category: `[{ categoryId, category, extras: [...] }]`. Categories are \
                    sorted by name, extras by name within each. A category without any extras to show is left out.

                    **Response key:** `extras`.
                    """)
    @ApiResponse(responseCode = "200", description = "The extras that can be included. Empty if there are none")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The variant does not exist")
    @GetMapping("/variants/{variantId}/extras/addable")
    public ResponseEntity<Envelopes.AddableExtrasResult> getAddableToVariant(@PathVariable UUID variantId){
        Envelopes.AddableExtrasResult extras = extrasService.getAddableToVariant(variantId);
        return ClientResponse.ok(extras);
    }
}
