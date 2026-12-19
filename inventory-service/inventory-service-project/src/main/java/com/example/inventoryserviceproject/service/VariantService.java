package com.example.inventoryserviceproject.service;

import com.example.inventoryserviceproject.dto.request.ReviewLinkExtraToVariant;
import com.example.inventoryserviceproject.dto.request.ReviewNewRoomVariant;
import com.example.inventoryserviceproject.exception.ConflictException;
import com.example.inventoryserviceproject.exception.InternalServerException;
import com.example.inventoryserviceproject.exception.NotFoundException;
import com.example.inventoryserviceproject.dto.request.ReviewVariantQuery;
import com.example.inventoryserviceproject.dto.response.RoomTypeVariantsResponse;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.dto.response.VariantIncludesResponse;
import com.example.inventoryserviceproject.dto.response.VariantOverviewResponse;
import com.example.inventoryserviceproject.dto.response.VariantResponse;
import com.example.inventoryserviceproject.mapper.VariantResMapper;
import com.example.inventoryserviceproject.model.*;
import com.example.inventoryserviceproject.repository.*;
import com.example.inventoryserviceproject.utils.PriceUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service containing the business logic for room type variants.
 */
@Service
public class VariantService {
    private final VariantRepository variantRepository;
    private final RoomTypesRepository roomTypesRepository;
    private final VariantIncludesRepository variantIncludesRepository;
    private final ExtrasService extrasService;
    private final ExtraRepository extraRepository;
    private final VariantInformationRepository variantInformationRepository;
    private final VariantResMapper variantResMapper;

    /**
     * Creates the service with the repositories, services and mapper it uses.
     *
     * @param variantRepository            repository for variants
     * @param roomTypesRepository          repository for room types
     * @param variantIncludesRepository    repository for variant-extra links
     * @param extrasService                service for extras
     * @param extraRepository              repository for extras
     * @param variantInformationRepository repository for variant information
     * @param variantResMapper             mapper that builds the variant response
     */
    public VariantService(
            VariantRepository variantRepository,
            RoomTypesRepository roomTypesRepository,
            VariantIncludesRepository variantIncludesRepository,
            ExtrasService extrasService,
            ExtraRepository extraRepository,
            VariantInformationRepository variantInformationRepository,
            VariantResMapper variantResMapper
    ){
        this.variantRepository = variantRepository;
        this.roomTypesRepository = roomTypesRepository;
        this.variantIncludesRepository = variantIncludesRepository;
        this.extrasService = extrasService;
        this.extraRepository = extraRepository;
        this.variantInformationRepository = variantInformationRepository;
        this.variantResMapper = variantResMapper;
    }

    /**
     * Retrieves the active variants of a room type that customers can choose
     * between, priced for the given stay and number of rooms. Prices include the
     * room type's price, so clients do not need to calculate anything.
     *
     * <p>Uses a fixed number of queries regardless of the number of variants:
     * everything is loaded in batches, then combined here.
     *
     * @param roomTypeId the id of the room type
     * @param query      the validated number of rooms and dates
     * @return the variants, lowest total first
     * @throws NotFoundException if the room type does not exist, is not active, or has no active variants
     */
    public RoomTypeVariantsResponse getRoomTypeVariants(UUID roomTypeId, ReviewVariantQuery query){
        RoomType roomType = roomTypesRepository.findById(roomTypeId)
                .filter(RoomType::getIsActive)
                .orElseThrow(() -> new NotFoundException("This room is not available"));

        List<RoomTypeVariant> variants = variantRepository.findAllByRoomTypeIdAndIsActiveTrue(roomTypeId);
        if (variants.isEmpty()) throw new NotFoundException("This room is not available");
        List<UUID> variantIds = variants.stream().map(RoomTypeVariant::getVariantId).toList();

        // Included extras of all variants, and the active extras they point to
        Map<UUID, List<VariantIncludes>> includesByVariant = variantIncludesRepository.findAllByIdVariantIdIn(variantIds)
                .stream()
                .collect(Collectors.groupingBy(VariantIncludes::getVariantId));
        Map<UUID, Extra> extrasById = extraRepository.findAllById(
                        includesByVariant.values().stream().flatMap(List::stream).map(VariantIncludes::getExtraId).distinct().toList())
                .stream()
                .filter(Extra::getIsActive)
                .collect(Collectors.toMap(Extra::getExtraId, Function.identity()));

        Map<UUID, VariantInformation> descriptionByVariant = variantInformationRepository.findAllByVariantIdInAndIsMainDescriptionTrue(variantIds)
                .stream()
                .collect(Collectors.toMap(VariantInformation::getVariantId, Function.identity()));

        int nights = PriceUtils.nights(query.from(), query.to());
        List<RoomTypeVariantsResponse.VariantInfo> variantInfos = variants.stream()
                .map(variant -> variantResMapper.toResponse(
                        variant,
                        roomType.getRoomPrice(),
                        descriptionByVariant.get(variant.getVariantId()),
                        includesByVariant.getOrDefault(variant.getVariantId(), List.of()),
                        extrasById,
                        nights,
                        query.rooms()))
                .sorted(Comparator.comparingInt(RoomTypeVariantsResponse.VariantInfo::total))
                .toList();

        return new RoomTypeVariantsResponse(variantInfos, nights, query.rooms(), PriceUtils.CURRENCY);
    }

    /**
     * Creates a new variant for a room type. The variant name must be unique
     * within the room type.
     *
     * @param request    the validated details of the new variant
     * @param roomTypeId the id of the room type the variant belongs to
     * @throws NotFoundException  if the room type does not exist
     * @throws ConflictException  if the room type already has a variant with this name
     */
    /**
     * Retrieves a variant of a room type with the extras it includes. Inactive
     * extras are left out, as in the variant list.
     *
     * @param roomTypeId the id of the room type
     * @param variantId  the id of the variant
     * @return the variant with its included extras
     * @throws NotFoundException if the variant does not exist, or belongs to another room type
     */
    public VariantResponse getVariant(UUID roomTypeId, UUID variantId){
        RoomTypeVariant variant = variantRepository.findByVariantIdAndRoomTypeId(variantId, roomTypeId)
                .orElseThrow(() -> new NotFoundException("Variant not found"));

        List<VariantIncludes> includes = variantIncludesRepository.findAllByIdVariantId(variantId);
        Map<UUID, Extra> extrasById = includes.isEmpty()
                ? Map.of()
                : extraRepository.findAllById(includes.stream().map(VariantIncludes::getExtraId).toList())
                        .stream()
                        .filter(Extra::getIsActive)
                        .collect(Collectors.toMap(Extra::getExtraId, Function.identity()));

        return variantResMapper.toVariantResponse(variant, includes, extrasById);
    }

    /**
     * Retrieves several variants with the extras they include, keyed by
     * variant id. Uses three queries regardless of how many ids are given.
     * Ids that do not match a variant are left out of the map, without an
     * error. Inactive extras are left out, as in the variant list.
     *
     * @param variantIds the ids of the variants; duplicates are returned once
     * @return the variants found, keyed by variant id
     */
    public Map<UUID, VariantIncludesResponse> getVariants(List<UUID> variantIds){
        List<RoomTypeVariant> variants = variantRepository.findAllById(variantIds);
        if (variants.isEmpty()) return Map.of();

        Map<UUID, List<VariantIncludes>> includesByVariant = variantIncludesRepository.findAllByIdVariantIdIn(
                        variants.stream().map(RoomTypeVariant::getVariantId).toList())
                .stream()
                .collect(Collectors.groupingBy(VariantIncludes::getVariantId));

        List<UUID> extraIds = includesByVariant.values().stream()
                .flatMap(List::stream)
                .map(VariantIncludes::getExtraId)
                .distinct()
                .toList();
        Map<UUID, Extra> extrasById = extraIds.isEmpty()
                ? Map.of()
                : extraRepository.findAllById(extraIds)
                        .stream()
                        .filter(Extra::getIsActive)
                        .collect(Collectors.toMap(Extra::getExtraId, Function.identity()));

        return variants.stream()
                .collect(Collectors.toMap(
                        RoomTypeVariant::getVariantId,
                        variant -> variantResMapper.toVariantIncludesResponse(
                                variant,
                                includesByVariant.getOrDefault(variant.getVariantId(), List.of()),
                                extrasById)));
    }

    /**
     * Retrieves an overview of all variants of a room type, active and
     * inactive, without prices. The room type is included once.
     *
     * @param roomTypeId the id of the room type
     * @return the response body with the room type and its variants, sorted by name
     * @throws NotFoundException if the room type does not exist
     */
    public Envelopes.VariantOverviewResult getVariantOverview(UUID roomTypeId){
        RoomType roomType = roomTypesRepository.findById(roomTypeId)
                .orElseThrow(() -> new NotFoundException("Room-type not found"));

        List<RoomTypeVariant> variants = variantRepository.findAllByRoomTypeIdOrderByVariantNameAsc(roomTypeId);
        VariantOverviewResponse overview = variantResMapper.toOverviewResponse(roomType, variants);

        return new Envelopes.VariantOverviewResult(overview);
    }

    /**
     * Creates and stores a new variant of an existing room type. The id is
     * returned so extras can be linked to the variant right after.
     *
     * @param request    the validated details of the new variant
     * @param roomTypeId the id of the room type the variant belongs to
     * @return the response body with the id of the new variant
     * @throws NotFoundException if the room type does not exist
     * @throws ConflictException if the room type already has a variant with the name
     */
    public Envelopes.CreatedVariantResult createRoomTypeVariant(ReviewNewRoomVariant request, UUID roomTypeId){
        boolean roomExists = roomTypesRepository.existsById(roomTypeId);
        if (!roomExists) throw new NotFoundException("Room-type not found");

        boolean variantExists = variantRepository.existsByVariantNameAndRoomTypeId(request.variantName(), roomTypeId);
        if ( variantExists) throw new ConflictException("Variant-name already in use");

        RoomTypeVariant variant = new RoomTypeVariant(request, roomTypeId);
        variantRepository.save(variant);

        return new Envelopes.CreatedVariantResult(variant.getVariantId());
    }

    /**
     * Links an extra to a variant, so it is included with the variant.
     *
     * @param request   the validated amount and visibility of the extra
     * @param variantId the id of the variant
     * @param extraId   the id of the extra
     * @throws NotFoundException       if the variant or the extra does not exist
     * @throws ConflictException       if the extra is already linked to the variant
     * @throws InternalServerException if the link could not be saved
     */
    public void linkExtraToVariant(ReviewLinkExtraToVariant request, UUID variantId, UUID extraId){
        boolean variantExists = variantRepository.existsById(variantId);
        if (!variantExists) throw new NotFoundException("Variant not found");

        extrasService.getExtraById(extraId);

        boolean linkExists = variantIncludesRepository.existsById(new VariantIncludesId(variantId, extraId));
        if ( linkExists) throw new ConflictException("Item already linked to variant");

        try {
            VariantIncludes variantIncludes = new VariantIncludes(variantId, extraId, request.amount(), request.showAmount());
            variantIncludesRepository.save(variantIncludes);
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error. Failed to link item to variant");
        }
    }
}
