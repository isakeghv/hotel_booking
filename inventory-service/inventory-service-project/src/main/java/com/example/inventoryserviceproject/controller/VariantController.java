package com.example.inventoryserviceproject.controller;


import com.example.inventoryserviceproject.dto.request.ReviewLinkExtraToVariant;
import com.example.inventoryserviceproject.dto.request.ReviewNewRoomVariant;
import com.example.inventoryserviceproject.dto.request.ReviewVariantQuery;
import com.example.inventoryserviceproject.dto.request.ReviewVariantsQuery;
import com.example.inventoryserviceproject.dto.response.RoomTypeVariantsResponse;
import com.example.inventoryserviceproject.dto.response.VariantIncludesResponse;
import com.example.inventoryserviceproject.dto.response.VariantResponse;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.service.VariantService;
import com.example.inventoryserviceproject.utils.ClientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * REST controller for managing room type variants.
 */
@Tag(name = "Variants")
@RestController
@RequestMapping("/api/inventory")
public class VariantController {
    private final VariantService variantService;

    /**
     * Creates the controller with the service it delegates to.
     *
     * @param variantService service containing the variant business logic
     */
    public VariantController(VariantService variantService){
        this.variantService = variantService;
    }

    /**
     * Creates a new variant of an existing room type.
     *
     * @param request    the validated details of the new variant
     * @param roomTypeId the id of the room type the variant belongs to
     * @return a response with the id of the created variant
     */
    @Operation(
            summary = "Create a variant of a room type",
            description = """
                    **Access: Manager.**

                    Adds an option to a room type, e.g. "With breakfast". `extraPrice` is added to the room's price: \
                    per night, or once per stay if `isPriceFixed` is true. The name must be unique within the room type.

                    **Response key:** `variantId`.
                    """)
    @ApiResponse(responseCode = "201", description = "The variant was created")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room type does not exist")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room type already has a variant with this name")
    @PostMapping("/roomtypes/{roomTypeId}/variants")
    public ResponseEntity<Envelopes.CreatedVariantResult> createRoomTypeVariant(
            @Valid @RequestBody ReviewNewRoomVariant request,
            @PathVariable UUID roomTypeId
    ){
        Envelopes.CreatedVariantResult variant = variantService.createRoomTypeVariant(request, roomTypeId);
        return ClientResponse.created(variant);
    }

    /**
     * Links an existing extra to a variant, so it is included with the variant.
     *
     * @param request   the validated amount and visibility of the extra
     * @param variantId the id of the variant
     * @param extrasId  the id of the extra to link
     * @return an empty successful response
     */
    @Operation(
            summary = "Include an extra in a variant",
            description = """
                    **Access: Manager.**

                    Includes an extra in a variant, e.g. breakfast in "With breakfast". `showAmount` decides whether \
                    customers see the amount ("2 × Parking") or only the name ("Breakfast").
                    """)
    @ApiResponse(responseCode = "204", content = @Content, description = "The extra was included")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The variant or the extra does not exist")
    @ApiResponse(responseCode = "409", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The extra is already included in the variant")
    @PostMapping("/variants/{variantId}/extras/{extrasId}")
    public ResponseEntity<Void> linkExtraToVariant(
            @Valid @RequestBody ReviewLinkExtraToVariant request,
            @PathVariable UUID variantId,
            @PathVariable UUID extrasId
    ){
        variantService.linkExtraToVariant(request, variantId, extrasId);

        return ClientResponse.okEmpty();
    }

    /**
     * Retrieves the active variants of a room type, priced for a stay and
     * number of rooms. Public endpoint: customers use it to choose a variant
     * after choosing a room type in the search.
     *
     * @param roomTypeId the id of the room type
     * @param query      the validated query: number of rooms, check-in and check-out dates
     * @return a response with the variants, lowest total first
     */
    @Operation(
            summary = "List the variants of a room type, with prices",
            description = """
                    **Access: Public.**

                    Lists the options a customer can choose between after picking a room type in the search, priced \
                    for the stay and number of rooms. Only what is specific to each variant is returned; the room type \
                    itself comes from the room type and search endpoints.

                    As it provides both room-variants along with the prices, the duration, and amount of rooms must be \
                    included in the query.

                    `total` is the full price for all rooms for the whole stay, room and variant together. \
                    `pricePerNight` is `total / nights`, rounded up, so it adds up also when a variant has a price \
                    per stay. Sorted by `total`, cheapest first.

                    For all variants of a room type without prices (staff), use `GET /inventory/roomtypes/{roomTypeId}/variants`.

                    **Response key:** `variants`.
                    """)
    @ApiResponse(responseCode = "200", description = "The variants, cheapest first")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input. `err` lists each invalid field with a message")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room type does not exist, is not active, or has no active variants")
    @GetMapping("/availability/roomtypes/{roomTypeId}/variants")
    public ResponseEntity<Envelopes.VariantsResult> getRoomTypeVariants(
            @PathVariable UUID roomTypeId,
            @Valid @ParameterObject @ModelAttribute ReviewVariantQuery query
    ){
        RoomTypeVariantsResponse variants = variantService.getRoomTypeVariants(roomTypeId, query);
        return ClientResponse.ok(new Envelopes.VariantsResult(variants));
    }

    /**
     * Retrieves an overview of all variants of a room type, active and
     * inactive, without prices.
     *
     * @param roomTypeId the id of the room type
     * @return a response with the room type and its variants
     */
    @Operation(
            summary = "List all variants of a room type",
            description = """
                    **Access: Staff.**

                    An overview of all variants of a room type, active and inactive, without prices. The room type is \
                    included once, with its variants sorted by name. Empty `variants` if the room type has none.

                    For the variants priced for a stay (customers), use \
                    `GET /inventory/availability/roomtypes/{roomTypeId}/variants`.

                    **Response key:** `roomType`.
                    """)
    @ApiResponse(responseCode = "200", description = "The room type with its variants")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The id is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The room type does not exist")
    @GetMapping("/roomtypes/{roomTypeId}/variants")
    public ResponseEntity<Envelopes.VariantOverviewResult> getVariantOverview(@PathVariable UUID roomTypeId){
        Envelopes.VariantOverviewResult overview = variantService.getVariantOverview(roomTypeId);
        return ClientResponse.ok(overview);
    }

    /**
     * Retrieves a variant of a room type, with the extras it includes.
     *
     * @param roomTypeId the id of the room type
     * @param variantId  the id of the variant
     * @return a response with the variant and its included extras
     */
    @Operation(
            summary = "Get a variant with the extras it includes",
            description = """
                    **Access: Public.**

                    Returns the variant's name and the extras it includes, each with its id, name and amount. \
                    `amount` is always the real amount, also for extras whose amount is hidden in the variant list. \
                    Inactive extras are left out. Inactive variants are still returned.

                    For several variants at once, use `GET /inventory/variants`.

                    **Response key:** `variant`.
                    """)
    @ApiResponse(responseCode = "200", description = "The variant")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "An id is not a valid UUID")
    @ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = Envelopes.ErrorResult.class)), description = "The variant does not exist, or belongs to another room type")
    @GetMapping("/roomtypes/{roomTypeId}/variants/{variantId}")
    public ResponseEntity<Envelopes.VariantResult> getVariant(
            @PathVariable UUID roomTypeId,
            @PathVariable UUID variantId
    ){
        VariantResponse variant = variantService.getVariant(roomTypeId, variantId);
        return ClientResponse.ok(new Envelopes.VariantResult(variant));
    }

    /**
     * Retrieves several variants with the extras they include, keyed by
     * variant id. Ids that do not match a variant are left out.
     *
     * @param query the validated variant ids, at most 100
     * @return a response with the variants, keyed by variant id
     */
    @Operation(
            summary = "Get several variants with the extras they include",
            description = """
                    **Access: Internal** (booking-service).

                    Takes 1-100 variant ids, as `?variantIds=<id>,<id>` or `?variantIds=<id>&variantIds=<id>`. \
                    The variants can belong to different room types.

                    Returns a map keyed by variant id, so a variant is found directly by its id. \
                    Ids that do not match a variant are **left out, without an error**: check whether the key exists. \
                    Duplicate ids are returned once.

                    Same content as `GET /inventory/roomtypes/{roomTypeId}/variants/{variantId}`: `amount` is always \
                    the real amount, inactive extras are left out, and inactive variants are still returned.

                    **Response key:** `variants`.
                    """)
    @ApiResponse(responseCode = "200", description = "The variants found, keyed by variant id")
    @ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = Envelopes.ValidationErrorResult.class)), description = "Invalid input: no ids, more than 100, or an id that is not a valid UUID")
    @GetMapping("/variants")
    public ResponseEntity<Envelopes.VariantsByIdResult> getVariants(@Valid @ParameterObject @ModelAttribute ReviewVariantsQuery query){
        Map<UUID, VariantIncludesResponse> variants = variantService.getVariants(query.variantIds());
        return ClientResponse.ok(new Envelopes.VariantsByIdResult(variants));
    }
}
