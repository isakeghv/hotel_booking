package com.example.bookingserviceproject.repository;

import com.example.bookingserviceproject.model.BookingAddon;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Extras on booked rooms. Only derived queries. Each query fetches the extra's
 * own cancellation in the same query: Hibernate cannot load it lazily, and would
 * otherwise run one more query per extra (the inherited {@code findById} /
 * {@code findAll*} do not, so they are not used). The room's id is read from its
 * unloaded reference, so the extras can be grouped by room without loading the rooms.
 */
public interface BookingAddonRepository extends JpaRepository<BookingAddon, UUID> {

    /**
     * @param bookingId the id of a booking
     * @return the extras on all of the booking's rooms
     */
    @EntityGraph(attributePaths = "cancellation")
    List<BookingAddon> findAllByBooking_BookingId(UUID bookingId);

    /**
     * @param bookingId the id of a booking
     * @return the extras on all of the booking's rooms, by name
     */
    @EntityGraph(attributePaths = "cancellation")
    List<BookingAddon> findAllByBooking_BookingIdOrderByNameAsc(UUID bookingId);

    /**
     * Finds one extra on a room. A room has each extra at most once
     * ({@code UNIQUE (item_id, extra_id)}), so these two ids identify one line.
     *
     * @param itemId  the id of the room
     * @param extraId the inventory id of the extra
     * @return the extra, or empty if the room does not have it
     */
    @EntityGraph(attributePaths = "cancellation")
    Optional<BookingAddon> findByItem_ItemIdAndExtraId(UUID itemId, UUID extraId);
}
