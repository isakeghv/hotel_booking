package com.example.bookingserviceproject.repository;

import com.example.bookingserviceproject.model.Booking;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Bookings. Only derived queries.
 * <p>
 * The lists are sorted with the bookingId as a tie-breaker, so bookings with
 * the same start date keep the same order from one page to the next. A {@code List} with a {@link Pageable} gives one
 * page without a count query.
 * <p>
 * Every query declared here except the locking one fetches the booking's
 * cancellation in the same query ({@code @EntityGraph}): Hibernate cannot load
 * it lazily, and would otherwise run one more query per booking. The inherited
 * {@code findById} / {@code findAll*} do not: use {@link #findByBookingId} instead. Whether a booking is cancelled is
 * filtered in the database with {@code Cancellation_IsNull} / {@code Cancellation_IsNotNull}.
 */
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    // The locking queries' timeout: 0 means FOR UPDATE NOWAIT, so a second request fails at once instead of waiting
    String LOCK_TIMEOUT_HINT = "jakarta.persistence.lock.timeout";
    String NO_WAIT = "0";
    // The answer when the lock is refused: a cancellation, check-in or check-out of the booking is running right now
    String BOOKING_BEING_CHANGED = "This booking is being changed right now. Please wait and try again later";
    // The answer when a user has no booking with the id: also when it belongs to someone else, so the two look the same
    String BOOKING_NOT_FOUND = "The requested booking cannot be found";

    /**
     * Finds a booking only if it belongs to the user, so a booking that does
     * not exist and one that belongs to someone else look the same.
     *
     * @param bookingId the id of the booking
     * @param userId    the id of the user
     * @return the booking, or empty if the user has no booking with this id
     */
    @EntityGraph(attributePaths = "cancellation")
    Optional<Booking> findByBookingIdAndUserId(UUID bookingId, UUID userId);

    /**
     * Finds any booking, with its cancellation. Used instead of {@code findById}, which takes no entity graph.
     *
     * @param bookingId the id of the booking
     * @return the booking, or empty if there is no booking with this id
     */
    @EntityGraph(attributePaths = "cancellation")
    Optional<Booking> findByBookingId(UUID bookingId);

    /**
     * Finds the user's booking and locks its row until the transaction ends, so
     * only one request can change it at a time. With a lock timeout of 0
     * ({@code FOR UPDATE NOWAIT}), a second request does not wait: it fails at
     * once with a {@link org.springframework.dao.PessimisticLockingFailureException}.
     * Must be called inside a transaction.
     * <p>
     * No entity graph: Postgres refuses {@code FOR UPDATE} on the nullable side of
     * the outer join it would add. The cancellation is loaded with one more query.
     *
     * @param bookingId the id of the booking
     * @param userId    the id of the user
     * @return the locked booking, or empty if the user has no booking with this id
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = LOCK_TIMEOUT_HINT, value = NO_WAIT))
    Optional<Booking> findLockedByBookingIdAndUserId(UUID bookingId, UUID userId);

    /**
     * Finds any booking, for staff, and locks its row the same way as
     * {@link #findLockedByBookingIdAndUserId}, without the owner check. Must be
     * called inside a transaction. No entity graph, for the same reason.
     *
     * @param bookingId the id of the booking
     * @return the locked booking, or empty if there is no booking with this id
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = LOCK_TIMEOUT_HINT, value = NO_WAIT))
    Optional<Booking> findLockedByBookingId(UUID bookingId);

    /**
     * The user's upcoming bookings: not cancelled, starting now or later.
     *
     * @param userId   the id of the user
     * @param now      the current time
     * @param pageable the page to return
     * @return the bookings, soonest first
     */
    @EntityGraph(attributePaths = "cancellation")
    List<Booking> findByUserIdAndCancellation_IsNullAndStartTimeGreaterThanEqualOrderByStartTimeAscBookingIdAsc(
            UUID userId, LocalDateTime now, Pageable pageable);

    /**
     * The user's previous bookings: not cancelled, started before now (a stay in progress included).
     *
     * @param userId   the id of the user
     * @param now      the current time
     * @param pageable the page to return
     * @return the bookings, most recent first
     */
    @EntityGraph(attributePaths = "cancellation")
    List<Booking> findByUserIdAndCancellation_IsNullAndStartTimeLessThanOrderByStartTimeDescBookingIdAsc(
            UUID userId, LocalDateTime now, Pageable pageable);

    /**
     * The user's bookings that are cancelled as a whole.
     *
     * @param userId   the id of the user
     * @param pageable the page to return
     * @return the bookings, latest start date first
     */
    @EntityGraph(attributePaths = "cancellation")
    List<Booking> findByUserIdAndCancellation_IsNotNullOrderByStartTimeDescBookingIdAsc(UUID userId, Pageable pageable);

    /**
     * The live bookings on a date, for staff: those that start, end, or are
     * ongoing on it, i.e. starting before the day ends and ending after it begins.
     *
     * @param dayEnd   the start of the next day (exclusive)
     * @param dayStart the start of the day (exclusive for the end time)
     * @param pageable the page to return
     * @return the bookings, earliest start first
     */
    @EntityGraph(attributePaths = "cancellation")
    List<Booking> findByCancellation_IsNullAndStartTimeLessThanAndEndTimeGreaterThanOrderByStartTimeAscBookingIdAsc(
            LocalDateTime dayEnd, LocalDateTime dayStart, Pageable pageable);

    /**
     * The bookings on a date that are cancelled as a whole, for staff. The same
     * dates as {@link #findByCancellation_IsNullAndStartTimeLessThanAndEndTimeGreaterThanOrderByStartTimeAscBookingIdAsc}.
     *
     * @param dayEnd   the start of the next day (exclusive)
     * @param dayStart the start of the day (exclusive for the end time)
     * @param pageable the page to return
     * @return the bookings, earliest start first
     */
    @EntityGraph(attributePaths = "cancellation")
    List<Booking> findByCancellation_IsNotNullAndStartTimeLessThanAndEndTimeGreaterThanOrderByStartTimeAscBookingIdAsc(
            LocalDateTime dayEnd, LocalDateTime dayStart, Pageable pageable);

    /**
     * All of a user's bookings, for staff: live and cancelled, previous,
     * current and upcoming, in one list.
     *
     * @param userId   the id of the user
     * @param pageable the page to return
     * @return the bookings, latest start first
     */
    @EntityGraph(attributePaths = "cancellation")
    List<Booking> findByUserIdOrderByStartTimeDescBookingIdAsc(UUID userId, Pageable pageable);
}
