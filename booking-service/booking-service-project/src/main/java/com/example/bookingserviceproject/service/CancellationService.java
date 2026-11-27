package com.example.bookingserviceproject.service;

import com.example.bookingserviceproject.dto.event.AddonCancelledPaymentEvent;
import com.example.bookingserviceproject.dto.event.ItemCancelledPaymentEvent;
import com.example.bookingserviceproject.exception.ConflictException;
import com.example.bookingserviceproject.exception.EventPublishException;
import com.example.bookingserviceproject.exception.NotFoundException;
import com.example.bookingserviceproject.exception.ServiceUnavailableException;
import com.example.bookingserviceproject.mapper.PaymentEventMapper;
import com.example.bookingserviceproject.messaging.InventoryEventPublisher;
import com.example.bookingserviceproject.messaging.PaymentEventPublisher;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.BookingAddon;
import com.example.bookingserviceproject.model.BookingDetails;
import com.example.bookingserviceproject.model.BookingItem;
import com.example.bookingserviceproject.model.CancelledAddon;
import com.example.bookingserviceproject.model.CancelledBooking;
import com.example.bookingserviceproject.model.CancelledBy;
import com.example.bookingserviceproject.model.CancelledItem;
import com.example.bookingserviceproject.repository.BookingAddonRepository;
import com.example.bookingserviceproject.repository.BookingItemRepository;
import com.example.bookingserviceproject.repository.BookingRepository;
import com.example.bookingserviceproject.repository.CancelledAddonRepository;
import com.example.bookingserviceproject.repository.CancelledBookingRepository;
import com.example.bookingserviceproject.repository.CancelledItemRepository;
import com.example.bookingserviceproject.utils.CancellationRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Cancelling paid bookings. The full flow is in 02-booking-flow.md ("Cancel a paid booking").
 * <p>
 * A cancelled booking is an umbrella: only its {@link CancelledBooking} is
 * saved, and its rooms and extras count as cancelled too. Refunds are decided by the
 * payment-service, which is told before the cancellation becomes final.
 */
@Service
public class CancellationService {
    private static final Logger log = LoggerFactory.getLogger(CancellationService.class);

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final BookingAddonRepository bookingAddonRepository;
    private final CancelledItemRepository cancelledItemRepository;
    private final CancelledAddonRepository cancelledAddonRepository;
    private final CancelledBookingRepository cancelledBookingRepository;
    private final PaymentEventPublisher paymentEventPublisher;
    private final PaymentEventMapper paymentEventMapper;
    private final InventoryEventPublisher inventoryEventPublisher;
    private final TransactionTemplate transactionTemplate;

    /**
     * Creates the service with its dependencies.
     *
     * @param bookingRepository          the bookings
     * @param bookingItemRepository      the booked rooms
     * @param bookingAddonRepository     the extras on booked rooms
     * @param cancelledItemRepository    the cancelled rooms
     * @param cancelledAddonRepository   the cancelled extras
     * @param cancelledBookingRepository the bookings cancelled as a whole
     * @param paymentEventPublisher      sends the events the payment-service listens to
     * @param paymentEventMapper         builds the payment event for a booking cancelled as a whole
     * @param inventoryEventPublisher    sends the events the inventory-service listens to
     * @param transactionManager         runs the cancellation in one transaction, ended inside this class
     */
    public CancellationService(BookingRepository bookingRepository, BookingItemRepository bookingItemRepository,
                               BookingAddonRepository bookingAddonRepository, CancelledItemRepository cancelledItemRepository,
                               CancelledAddonRepository cancelledAddonRepository,
                               CancelledBookingRepository cancelledBookingRepository,
                               PaymentEventPublisher paymentEventPublisher, PaymentEventMapper paymentEventMapper,
                               InventoryEventPublisher inventoryEventPublisher, PlatformTransactionManager transactionManager){
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.bookingAddonRepository = bookingAddonRepository;
        this.cancelledItemRepository = cancelledItemRepository;
        this.cancelledAddonRepository = cancelledAddonRepository;
        this.cancelledBookingRepository = cancelledBookingRepository;
        this.paymentEventPublisher = paymentEventPublisher;
        this.paymentEventMapper = paymentEventMapper;
        this.inventoryEventPublisher = inventoryEventPublisher;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * Cancels one of the user's bookings. The payment-service is told inside the
     * transaction, before the commit: if it cannot be told, nothing is cancelled.
     * Inventory is told after the commit, so it only frees rooms of a booking that is really cancelled.
     *
     * @param userId    the id of the user
     * @param bookingId the id of the booking
     * @throws NotFoundException           if the user has no booking with this id
     * @throws ConflictException           if it is already cancelled, being cancelled right now, or has started
     * @throws ServiceUnavailableException if the payment-service could not be told, so nothing was cancelled
     */
    public void cancelMyBooking(UUID userId, UUID bookingId){
        // Steps 1-5 in one transaction: an exception rolls everything back
        List<UUID> itemIds = inCancellationTransaction("booking", bookingId, userId,
                () -> cancelBookingInTransaction(userId, bookingId));

        // 6. After the commit, without waiting. A failure is only logged: the rooms stay blocked in inventory until fixed
        inventoryEventPublisher.bookingCancelled(bookingId, itemIds);
        log.info("Booking {} cancelled by user {}", bookingId, userId);
    }

    /**
     * Cancels any booking, for staff. The same flow as {@link #cancelMyBooking},
     * without the owner check, and also refused when a guest has checked in to
     * an active room. The payment event's user is the customer who booked.
     *
     * @param staffId              the id of the staff member who cancels
     * @param bookingId            the id of the booking
     * @param ignoreRefundDeadline true to have it refunded regardless of the refund deadline
     * @throws NotFoundException           if there is no booking with this id
     * @throws ConflictException           if it is already cancelled, being cancelled right now, has started,
     *                                     or a guest has checked in
     * @throws ServiceUnavailableException if the payment-service could not be told, so nothing was cancelled
     */
    public void cancelBookingAsStaff(UUID staffId, UUID bookingId, boolean ignoreRefundDeadline){
        List<UUID> itemIds = inCancellationTransaction("booking", bookingId, staffId,
                () -> cancelBookingAsStaffInTransaction(staffId, bookingId, ignoreRefundDeadline));

        // After the commit, without waiting, as for the customer. Deliberately not logged: the CancelledBooking row records the staff member
        inventoryEventPublisher.bookingCancelled(bookingId, itemIds);
    }

    /**
     * Cancels one room of the user's booking, and with it the extras on that
     * room. If it was the last active room, the whole booking is cancelled too.
     * The payment-service is told inside the transaction, before the commit: if
     * it cannot be told, nothing is cancelled. Inventory is told after the commit.
     *
     * @param userId    the id of the user
     * @param bookingId the id of the booking
     * @param itemId    the id of the room
     * @throws NotFoundException           if the user has no booking with this id, or the room is not in it
     * @throws ConflictException           if the booking is cancelled, being cancelled right now, or has started,
     *                                     or the room is already cancelled
     * @throws ServiceUnavailableException if the payment-service could not be told, so nothing was cancelled
     */
    public void cancelMyRoom(UUID userId, UUID bookingId, UUID itemId){
        inCancellationTransaction("room", bookingId, userId, () -> cancelRoomInTransaction(userId, bookingId, itemId));

        // After the commit, without waiting: only this room is freed
        inventoryEventPublisher.bookingCancelled(bookingId, List.of(itemId));
        log.info("Room {} of booking {} cancelled by user {}", itemId, bookingId, userId);
    }

    /**
     * Cancels one extra on a room of the user's booking. The room and its other
     * extras are not affected, also when it is the room's last extra. The
     * payment-service is told inside the transaction, before the commit: if it
     * cannot be told, nothing is cancelled. Nothing is sent to inventory: extras are not held there.
     *
     * @param userId    the id of the user
     * @param bookingId the id of the booking
     * @param itemId    the id of the room
     * @param extraId   the inventory id of the extra on the room
     * @throws NotFoundException           if the user has no booking with this id, or the room or the extra is not in it
     * @throws ConflictException           if the booking is cancelled, being cancelled right now, or has started,
     *                                     or the room or the extra is already cancelled
     * @throws ServiceUnavailableException if the payment-service could not be told, so nothing was cancelled
     */
    public void cancelMyExtra(UUID userId, UUID bookingId, UUID itemId, UUID extraId){
        inCancellationTransaction("extra", bookingId, userId, () -> cancelExtraInTransaction(userId, bookingId, itemId, extraId));
        log.info("Extra {} on room {} of booking {} cancelled by user {}", extraId, itemId, bookingId, userId);
    }

    /**
     * Steps 1-4 of cancelling a whole booking. Runs inside the transaction,
     * which is committed (step 5) when this returns, and rolled back if it throws.
     *
     * @param userId    the id of the user
     * @param bookingId the id of the booking
     * @return the ids of the booking's rooms, for inventory
     */
    private List<UUID> cancelBookingInTransaction(UUID userId, UUID bookingId){
        // 1. Lock the booking without waiting: a second request while this one runs fails at once
        Booking booking = lockMyBooking(userId, bookingId, "Booking not found");

        // 2. Can it be cancelled?
        checkCanBeCancelled(booking);
        BookingDetails details = loadDetails(booking);

        // 3-4. Cancel, and tell the payment-service
        return cancelWholeBooking(details, CancelledBooking.byCustomer(booking, Instant.now()));
    }

    /**
     * The staff's steps 1-4 of cancelling a whole booking, inside the
     * transaction, like {@link #cancelBookingInTransaction}.
     *
     * @param staffId              the id of the staff member who cancels
     * @param bookingId            the id of the booking
     * @param ignoreRefundDeadline true to have it refunded regardless of the refund deadline
     * @return the ids of the booking's rooms, for inventory
     */
    private List<UUID> cancelBookingAsStaffInTransaction(UUID staffId, UUID bookingId, boolean ignoreRefundDeadline){
        // 1. Lock any booking without waiting: also refuses a customer cancelling the same booking right now
        Booking booking = bookingRepository.findLockedByBookingId(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        // 2. Can it be cancelled? The cheap checks first: the checked-in check needs the rooms
        CancellationRules.checkCanBeCancelled(booking);
        BookingDetails details = loadDetails(booking);
        CancellationRules.checkNoGuestCheckedIn(details);

        // 3-4. Cancel, and tell the payment-service
        return cancelWholeBooking(details, CancelledBooking.byStaff(booking, Instant.now(), staffId, ignoreRefundDeadline));
    }

    /**
     * Steps 3-4 of cancelling a whole booking, the same for the customer and
     * staff: saves the cancellation and tells the payment-service. Must run
     * inside the transaction, after the booking was locked and checked.
     *
     * @param details      the booking with its rooms and extras
     * @param cancellation the booking's cancellation, not saved yet
     * @return the ids of the booking's rooms, for inventory
     */
    private List<UUID> cancelWholeBooking(BookingDetails details, CancelledBooking cancellation){
        // Rooms or extras cancelled earlier are not refunded again: only what is still active
        int amount = details.activeAmount();

        // 3. Write it to the database now, so a database problem shows before the payment-service is told.
        // The UNIQUE booking_id is a second guard against cancelling the same booking twice
        cancelledBookingRepository.save(cancellation);
        cancelledBookingRepository.flush();

        // 4. Tell the payment-service, waiting for Kafka. If this throws, the cancellation is rolled back
        paymentEventPublisher.bookingCancelled(paymentEventMapper.toBookingCancelled(cancellation, amount));

        return details.items().stream().map(BookingItem::getItemId).toList();
    }

    /**
     * Cancels one room inside the transaction, which is committed when this
     * returns, and rolled back if it throws.
     *
     * @param userId    the id of the user
     * @param bookingId the id of the booking
     * @param itemId    the id of the room
     * @return nothing: inventory only needs the room's own id
     */
    private Void cancelRoomInTransaction(UUID userId, UUID bookingId, UUID itemId){
        // Lock the booking without waiting: no other cancellation on this booking runs at the same time.
        // A missing booking and a room that is not in it give the same answer, so nobody learns which ids exist
        Booking booking = lockMyBooking(userId, bookingId, "Room not found");
        BookingDetails details = loadDetails(booking);
        BookingItem item = details.items().stream()
                .filter(room -> room.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Room not found"));

        checkCanBeCancelled(booking);
        if (item.isCancelledOnItsOwn()) throw new ConflictException("This room is already cancelled");

        // Its extras are cancelled with it (no rows of their own), so the amount includes those still active
        int amount = details.activeAmountOf(item);
        // A booking cannot be active without an active room
        boolean lastActiveRoom = details.activeItems().size() == 1;

        // The room, the booking (if it was the last room) and the event all get the same time
        Instant cancelledAt = Instant.now();
        cancelledItemRepository.save(new CancelledItem(item, booking, cancelledAt, CancelledBy.CUSTOMER));
        if (lastActiveRoom) cancelledBookingRepository.save(CancelledBooking.byCustomer(booking, cancelledAt));
        // Write it to the database now, so a database problem shows before the payment-service is told.
        // The UNIQUE item_id (and booking_id) is a second guard against cancelling the same room (or booking) twice.
        // Flushes everything saved in this transaction: the room's row and, on the last room, the booking's row
        cancelledItemRepository.flush();

        // Always this one event, also for the last room: it covers the room and its extras
        paymentEventPublisher.itemCancelled(new ItemCancelledPaymentEvent(
                bookingId, itemId, userId, amount, booking.getStartTime(), cancelledAt, false));
        return null;
    }

    /**
     * Cancels one extra inside the transaction, which is committed when this
     * returns, and rolled back if it throws. Uses targeted queries instead of
     * loading the whole booking, so a booking with many rooms and extras costs
     * no more memory than a small one.
     *
     * @param userId    the id of the user
     * @param bookingId the id of the booking
     * @param itemId    the id of the room
     * @param extraId   the inventory id of the extra on the room
     * @return nothing
     */
    private Void cancelExtraInTransaction(UUID userId, UUID bookingId, UUID itemId, UUID extraId){
        // A missing booking, room or extra gives the same answer, so nobody learns which ids exist
        Booking booking = lockMyBooking(userId, bookingId, "Extra not found");
        BookingItem item = bookingItemRepository.findByItemIdAndBooking_BookingId(itemId, bookingId)
                .orElseThrow(() -> new NotFoundException("Extra not found"));
        BookingAddon addon = bookingAddonRepository.findByItem_ItemIdAndExtraId(itemId, extraId)
                .orElseThrow(() -> new NotFoundException("Extra not found"));

        checkCanBeCancelled(booking);
        // A cancelled room's extras are cancelled with it
        if (item.isCancelledOnItsOwn()) throw new ConflictException("This room is already cancelled");
        if (addon.isCancelledOnItsOwn()) throw new ConflictException("This extra is already cancelled");

        Instant cancelledAt = Instant.now();
        cancelledAddonRepository.save(new CancelledAddon(addon, booking, cancelledAt, CancelledBy.CUSTOMER));
        // Write it to the database now, so a database problem shows before the payment-service is told.
        // The UNIQUE addon_id is a second guard against cancelling the same extra twice
        cancelledAddonRepository.flush();

        paymentEventPublisher.addonCancelled(new AddonCancelledPaymentEvent(
                bookingId, addon.getAddonId(), userId, addon.getPrice(), booking.getStartTime(), cancelledAt, false));
        return null;
    }

    /**
     * Runs a cancellation in one transaction, and turns its failures into
     * errors the user understands. An exception rolls everything back.
     *
     * @param what          what is cancelled, for the error message, e.g. "booking" or "room"
     * @param bookingId     the id of the booking, for the logs
     * @param cancelledById the id of who cancels (the customer, or staff), for the logs
     * @param work          the cancellation
     * @param <T>           the type of its result
     * @return the result of the cancellation
     * @throws ConflictException           if another request is cancelling something on this booking right now
     * @throws ServiceUnavailableException if the payment-service could not be told
     */
    private <T> T inCancellationTransaction(String what, UUID bookingId, UUID cancelledById, Supplier<T> work){
        try {
            return transactionTemplate.execute(status -> work.get());
        } catch (PessimisticLockingFailureException e){
            // Another request holds the lock: it is cancelling something on this booking right now. Refused at once
            throw new ConflictException("This booking is already being cancelled");
        } catch (EventPublishException e){
            log.error("The {} of booking {} (cancelled by {}) was not cancelled: the payment-service could not be told", what, bookingId, cancelledById, e);
            throw new ServiceUnavailableException("The " + what + " could not be cancelled right now. Please try again later");
        }
    }

    /**
     * Finds the user's booking and locks its row without waiting. Must be called inside the transaction.
     * <p>
     * Every cancellation locks the <b>whole booking</b>, also when only one room or one extra is cancelled,
     * not just that room or extra. With separate locks per room or extra, two cancellations on the same
     * booking could run at the same time and miss each other's changes, which are not committed yet:
     * <ul>
     *     <li>A room (or extra) and the whole booking cancelled at the same moment: the whole-booking
     *     cancellation does not see the room as cancelled, and counts it in the amount to refund again.
     *     The payment-service would refund the room twice, and the booking-service would not know.</li>
     *     <li>Two rooms cancelled at the same moment: each sees the other as still active, so neither
     *     cancels the booking, leaving an active booking with no active rooms.</li>
     * </ul>
     * With one lock per booking, they run one after the other, and the second sees what the first did.
     *
     * @param userId          the id of the user
     * @param bookingId       the id of the booking
     * @param notFoundMessage the message if the user has no booking with this id
     * @return the locked booking
     * @throws NotFoundException if the user has no booking with this id
     */
    private Booking lockMyBooking(UUID userId, UUID bookingId, String notFoundMessage){
        return bookingRepository.findLockedByBookingIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new NotFoundException(notFoundMessage));
    }

    /**
     * Only upcoming, active bookings (and their rooms and extras) can be cancelled.
     *
     * @param booking the booking
     * @throws ConflictException if it is already cancelled, or has started
     */
    private void checkCanBeCancelled(Booking booking){
        if (booking.isCancelled()) throw new ConflictException("This booking is already cancelled");
        if (booking.getStartTime().isBefore(LocalDateTime.now())){
            throw new ConflictException("This booking has already started, and can no longer be cancelled");
        }
    }

    /**
     * Loads the rooms and extras of a booking, one query each, with their cancellations.
     *
     * @param booking the booking
     * @return the booking with its rooms and extras
     */
    private BookingDetails loadDetails(Booking booking){
        UUID bookingId = booking.getBookingId();
        return new BookingDetails(
                booking,
                bookingItemRepository.findAllByBooking_BookingId(bookingId),
                bookingAddonRepository.findAllByBooking_BookingId(bookingId));
    }
}
