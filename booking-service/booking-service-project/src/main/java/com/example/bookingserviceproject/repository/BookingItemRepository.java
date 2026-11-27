package com.example.bookingserviceproject.repository;

import com.example.bookingserviceproject.model.BookingItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Booked rooms. Only derived queries. Each query fetches the room's own
 * cancellation in the same query: Hibernate cannot load it lazily, and would
 * otherwise run one more query per room. The inherited {@code findById} /
 * {@code findAll*} do not, so they are not used.
 */
public interface BookingItemRepository extends JpaRepository<BookingItem, UUID> {

    /**
     * @param bookingId the id of a booking
     * @return the booking's rooms
     */
    @EntityGraph(attributePaths = "cancellation")
    List<BookingItem> findAllByBooking_BookingId(UUID bookingId);

    /**
     * @param bookingId the id of a booking
     * @return the booking's rooms, by check-in, then room number
     */
    @EntityGraph(attributePaths = "cancellation")
    List<BookingItem> findAllByBooking_BookingIdOrderByFromTimeAscRoomNumberAsc(UUID bookingId);

    /**
     * Loads the rooms of several bookings in one query. They can be grouped by
     * booking without loading the bookings: the booking's id is read from its
     * unloaded reference.
     *
     * @param bookingIds the ids of the bookings
     * @return the rooms of all those bookings
     */
    @EntityGraph(attributePaths = "cancellation")
    List<BookingItem> findAllByBooking_BookingIdIn(Collection<UUID> bookingIds);

    /**
     * Finds one room, with its own cancellation. Used instead of {@code findById}, which takes no entity graph.
     *
     * @param itemId the id of the room
     * @return the room, or empty if there is no room with this id
     */
    @EntityGraph(attributePaths = "cancellation")
    Optional<BookingItem> findByItemId(UUID itemId);

    /**
     * Finds a room only if it belongs to the booking.
     *
     * @param itemId    the id of the room
     * @param bookingId the id of the booking
     * @return the room, or empty if the booking has no room with this id
     */
    @EntityGraph(attributePaths = "cancellation")
    Optional<BookingItem> findByItemIdAndBooking_BookingId(UUID itemId, UUID bookingId);
}
