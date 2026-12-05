package com.example.inventoryserviceproject.service;

import com.example.inventoryserviceproject.cache.CartItem;
import com.example.inventoryserviceproject.cache.ReservedCache;
import com.example.inventoryserviceproject.dto.request.ReviewNewRoom;
import com.example.inventoryserviceproject.dto.request.ReviewOccupyRoom;
import com.example.inventoryserviceproject.dto.response.Envelopes;
import com.example.inventoryserviceproject.dto.response.OccupiedRoomResponse;
import com.example.inventoryserviceproject.dto.response.RoomOverviewResponse;
import com.example.inventoryserviceproject.exception.ConflictException;
import com.example.inventoryserviceproject.exception.InternalServerException;
import com.example.inventoryserviceproject.exception.NotFoundException;
import com.example.inventoryserviceproject.exception.UnauthorizedException;
import com.example.inventoryserviceproject.mapper.OccupiedRoomResMapper;
import com.example.inventoryserviceproject.mapper.RoomOverviewResMapper;
import com.example.inventoryserviceproject.model.OccupiedRoom;
import com.example.inventoryserviceproject.model.Room;
import com.example.inventoryserviceproject.repository.OccupiedRoomRepository;
import com.example.inventoryserviceproject.repository.RoomRepository;
import com.example.inventoryserviceproject.repository.RoomTypesRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service containing the business logic for single rooms (not room types),
 * such as their availability.
 */
@Service
public class RoomService {
    private static final int ROOMS_PER_PAGE = 20;

    private final RoomRepository roomRepository;
    private final OccupiedRoomRepository occupiedRoomRepository;
    private final RoomTypesRepository roomTypesRepository;
    private final OccupiedRoomResMapper occupiedRoomResMapper;
    private final RoomOverviewResMapper roomOverviewResMapper;
    private final ReservedCache reservedCache;
    private final LocalTime checkInTime;
    private final LocalTime checkOutTime;

    /**
     * Creates the service with the repositories, mapper and cache it uses.
     *
     * @param roomRepository         repository for single rooms
     * @param occupiedRoomRepository repository for the periods rooms are unavailable
     * @param roomTypesRepository    repository for room types
     * @param occupiedRoomResMapper  mapper that builds the occupied room response
     * @param roomOverviewResMapper  mapper that builds the room overview response
     * @param reservedCache          cache holding rooms in users' carts
     * @param checkInTime            the hotel's check-in time, e.g. 15:00
     * @param checkOutTime           the hotel's check-out time, e.g. 12:00
     */
    public RoomService(
            RoomRepository roomRepository,
            OccupiedRoomRepository occupiedRoomRepository,
            RoomTypesRepository roomTypesRepository,
            OccupiedRoomResMapper occupiedRoomResMapper,
            RoomOverviewResMapper roomOverviewResMapper,
            ReservedCache reservedCache,
            @Value("${hotel.checkin.time}") String checkInTime,
            @Value("${hotel.checkout.time}") String checkOutTime
    ){
        this.roomRepository = roomRepository;
        this.occupiedRoomRepository = occupiedRoomRepository;
        this.roomTypesRepository = roomTypesRepository;
        this.occupiedRoomResMapper = occupiedRoomResMapper;
        this.roomOverviewResMapper = roomOverviewResMapper;
        this.reservedCache = reservedCache;
        this.checkInTime = LocalTime.parse(checkInTime);
        this.checkOutTime = LocalTime.parse(checkOutTime);
    }

    /**
     * Creates a new room belonging to a room type. Room numbers are unique
     * across the whole hotel, not only within the room type.
     *
     * @param request    the validated details of the new room
     * @param roomTypeId the id of the room type the room belongs to
     * @return the created room
     * @throws NotFoundException       if the room type does not exist
     * @throws ConflictException       if a room with the room number already exists
     * @throws InternalServerException if the room could not be saved
     */
    public Room createRoom(ReviewNewRoom request, UUID roomTypeId){
        boolean roomTypeExists = roomTypesRepository.existsById(roomTypeId);
        if (!roomTypeExists) throw new NotFoundException("The selected room type does not exist");

        boolean roomNumberExists = roomRepository.existsByRoomNumber(request.roomNumber());
        if ( roomNumberExists) throw new ConflictException("Room number " + request.roomNumber() + " is already in use");

        // The unique constraint on room_number catches two requests creating the same room number at the same time
        try {
            Room room = new Room(request, roomTypeId);
            return roomRepository.saveAndFlush(room);
        } catch (DataIntegrityViolationException e){
            throw new ConflictException("Room number " + request.roomNumber() + " is already in use");
        } catch (DataAccessException e){
            throw new InternalServerException("Something went wrong while creating the room. Please try again");
        }
    }

    /**
     * Marks a room as unavailable for a period of time.
     *
     * <p>Used both when a customer books a room, and when an employee, manager or
     * owner sets a room as unavailable. The permission level of the caller
     * decides which of the two it is:
     * <ul>
     *     <li>0 (customer): the period is caused by a booking, so {@code booked} is true</li>
     *     <li>1, 2 or 3 (employee, manager, owner): the room is set as unavailable,
     *     so {@code booked} is false</li>
     * </ul>
     *
     * @param request         the validated period the room is unavailable
     * @param roomId          the id of the room
     * @param permissionLevel the permission level of the caller
     * @throws UnauthorizedException   if the permission level is not 0, 1, 2 or 3
     * @throws NotFoundException       if the room does not exist or is not active
     * @throws ConflictException       if the room is already unavailable, or held in a customer's cart, during the period
     * @throws InternalServerException if the period could not be saved, or the cache cannot be reached
     */
    public void occupyRoom(ReviewOccupyRoom request, UUID roomId, int permissionLevel){
        boolean booked = switch (permissionLevel){
            case 0 -> true;
            case 1, 2, 3 -> false;
            default -> throw new UnauthorizedException("Not permitted");
        };

        boolean roomIsActive = roomRepository.findById(roomId).map(Room::getIsActive).orElse(false);
        if (!roomIsActive) throw new NotFoundException("Room not found, or it is not active");

        boolean isOccupied = occupiedRoomRepository.existsByRoomIdAndFromTimeLessThanAndToTimeGreaterThan(roomId, request.to(), request.from());
        if ( isOccupied) throw new ConflictException("Room is unavailable during this period");

        // A room in a customer's cart is not in the database yet, only held in the cache.
        // Blocking it would make storing the customer's booking fail when they complete it
        try {
            boolean isHeld = !reservedCache.findHeldRoomIds(List.of(roomId), overlappingNights(request.from(), request.to())).isEmpty();
            if (isHeld) throw new ConflictException("A customer is currently booking this room for this period. Please try again later");
        } catch (RedisConnectionFailureException e){
            throw new InternalServerException("Could not check whether the room is being booked. Please try again");
        }

        // The check above gives a clear error in most cases, but two requests arriving at the same time can
        // both pass it. The exclusion constraint on the table then rejects the second one, which ends up here.
        // saveAndFlush is used so the insert happens now, and the violation is thrown and caught in this method.
        try {
            OccupiedRoom occupiedRoom = new OccupiedRoom(roomId, request.from(), request.to(), booked);
            occupiedRoomRepository.saveAndFlush(occupiedRoom);
        } catch (DataIntegrityViolationException e){
            throw new ConflictException("Room is unavailable during this period");
        } catch (DataAccessException e){
            throw new InternalServerException("Internal server error. Failed to set room as unavailable");
        }
    }

    /**
     * Finds the nights whose stay overlaps a period. Rooms are held in the cache
     * per night, where night D lasts from check-in on D to check-out on D + 1.
     * So e.g. a period from 10:00 to 14:00 overlaps the night before (the guest
     * leaves at check-out), but not the night starting that day (check-in is later).
     *
     * @param from when the period starts
     * @param to   when the period ends
     * @return the nights overlapping the period
     */
    private List<LocalDate> overlappingNights(LocalDateTime from, LocalDateTime to){
        // The night before "from" can still be going on, until its check-out
        return from.toLocalDate().minusDays(1).datesUntil(to.toLocalDate().plusDays(1))
                .filter(night -> night.atTime(checkInTime).isBefore(to) && night.plusDays(1).atTime(checkOutTime).isAfter(from))
                .toList();
    }

    /**
     * Makes a room available again by removing a period in which it is unavailable.
     *
     * <p>This is the safety net for {@link #deleteOccupation}: it only allows
     * removing periods set by an employee, manager or owner ({@code booked} is
     * false). Periods caused by a booking are refused, so a booked room cannot be
     * made available without the booking being changed, which would allow
     * double bookings.
     *
     * <p>Transactional so the check and the delete run as one unit.
     *
     * @param roomId     the id of the room
     * @param occupiedId the id of the period to remove
     * @throws NotFoundException       if the period does not exist for the room
     * @throws ConflictException       if the period is caused by a booking
     * @throws InternalServerException if the period could not be removed
     */
    @Transactional
    public void releaseRoom(UUID roomId, UUID occupiedId){
        Optional<OccupiedRoom> optOccupied = occupiedRoomRepository.findById(occupiedId);
        if (optOccupied.isEmpty() || !optOccupied.get().getRoomId().equals(roomId)){
            throw new NotFoundException("This room is not set as unavailable for the selected period");
        }

        if (optOccupied.get().getBooked()){
            throw new ConflictException("The room is booked by a customer for this period, and cannot be made available here");
        }

        deleteOccupation(occupiedId);
    }

    /**
     * Removes a period in which a room is unavailable, regardless of whether it
     * was caused by a booking. Private, so it is only used through methods that
     * first check whether the removal is allowed, such as {@link #releaseRoom}.
     *
     * @param occupiedId the id of the period to remove
     * @throws InternalServerException if the period could not be removed
     */
    private void deleteOccupation(UUID occupiedId){
        try {
            occupiedRoomRepository.deleteById(occupiedId);
        } catch (DataAccessException e){
            throw new InternalServerException("Something went wrong while making the room available. Please try again");
        }
    }

    /**
     * Retrieves the periods set by an employee, manager or owner in which rooms
     * are unavailable, that are either ongoing or in the future. Each period
     * includes the room and room type it belongs to.
     *
     * @return the periods sorted by when they start, or an empty list if there are none
     */
    public List<OccupiedRoomResponse> getEmployeeOccupations(){
        // Staff-set only (booked = false), ending after now -> ongoing + future.
        // Room and room type are joined in the same query (@EntityGraph)
        List<OccupiedRoom> occupations = occupiedRoomRepository.findAllByBookedAndToTimeAfterOrderByFromTimeAsc(false, LocalDateTime.now());

        return occupations.stream()
                .map(occupiedRoomResMapper::toResponse)
                .toList();
    }

    /**
     * Retrieves one page of the overview of all rooms, active and inactive,
     * sorted by room number, lowest first. {@value #ROOMS_PER_PAGE} rooms per
     * page: page 1 gives rooms 1-20, page 2 gives 21-40. Does not check whether
     * more pages exist; a page past the last one is empty.
     *
     * @param page the page, from 1. Values below 1 give page 1
     * @return the response body with the rooms of the page
     */
    public Envelopes.RoomsResult getRooms(int page){
        // Pages start at 1 for the caller, at 0 for Spring Data
        int pageIndex = Math.max(page, 1) - 1;
        Pageable pageable = PageRequest.of(pageIndex, ROOMS_PER_PAGE);

        // Room type is joined in the same query (@EntityGraph)
        List<Room> rooms = roomRepository.findAllByOrderByRoomNumberAsc(pageable);
        List<RoomOverviewResponse> roomOverviews = rooms.stream()
                .map(roomOverviewResMapper::toResponse)
                .toList();

        return new Envelopes.RoomsResult(roomOverviews);
    }

    /**
     * Stores the rooms of a completed booking as occupied ({@code booked} is true).
     * All rooms are stored in one transaction, so either all of them or none are stored.
     *
     * <p>Each period gets the cart item's id, so if the same booking is confirmed
     * twice, e.g. when an event is delivered again, the rooms already stored are skipped.
     *
     * @param items the rooms of the booking, from the user's cart
     * @return the number of rooms stored, not counting those already stored
     * @throws ConflictException if any of the rooms has become unavailable in the meantime
     */
    @Transactional
    public int saveBookedRooms(List<CartItem> items){
        // One query for those already stored, instead of one per room
        Set<UUID> alreadySaved = occupiedRoomRepository.findAllById(items.stream().map(CartItem::itemId).toList())
                .stream()
                .map(OccupiedRoom::getOccupiedId)
                .collect(Collectors.toSet());

        List<OccupiedRoom> toSave = items.stream()
                .filter(item -> !alreadySaved.contains(item.itemId()))
                .map(item -> new OccupiedRoom(item.itemId(), item.roomId(), item.from(), item.to(), true))
                .toList();

        // Flushed here so a violation of the overlap constraint is thrown and caught in this method
        try {
            occupiedRoomRepository.saveAllAndFlush(toSave);
        } catch (DataIntegrityViolationException e){
            throw new ConflictException("One or more of the rooms are no longer available");
        }
        return toSave.size();
    }

    /**
     * Makes the rooms of a cancelled booking available again, by deleting their
     * periods. The ids are the booking's item ids, which are also the periods' ids,
     * as they were stored with the cart item's id when the booking was confirmed.
     *
     * <p>Only periods caused by bookings are deleted, never periods set by staff.
     * Ids that do not exist are ignored, so cancelling twice is safe. Checking that
     * the booking belongs to the user is done by the booking-service.
     *
     * @param itemIds the item ids of the cancelled booking
     * @return the number of rooms made available
     */
    @Transactional
    public long cancelBookedRooms(List<UUID> itemIds){
        return occupiedRoomRepository.deleteAllByOccupiedIdInAndBookedTrue(itemIds);
    }
}
