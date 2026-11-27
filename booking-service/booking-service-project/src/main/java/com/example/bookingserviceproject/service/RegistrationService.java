package com.example.bookingserviceproject.service;

import com.example.bookingserviceproject.exception.ConflictException;
import com.example.bookingserviceproject.exception.NotFoundException;
import com.example.bookingserviceproject.model.Booking;
import com.example.bookingserviceproject.model.BookingItem;
import com.example.bookingserviceproject.repository.BookingItemRepository;
import com.example.bookingserviceproject.repository.BookingRepository;
import com.example.bookingserviceproject.utils.RegistrationRules;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * Registering guests checking in to and out of booked rooms, for staff. Nothing is sent to
 * other services. The rules are in {@link RegistrationRules}.
 * <p>
 * Each registration locks the room's <b>booking</b>, the same lock every
 * cancellation takes, so a registration (check-in or check-out) and a
 * cancellation of the same booking never run at the same time: a staff cancel would otherwise not see a
 * check-in that is not committed yet.
 */
@Service
public class RegistrationService {
    private static final String ROOM_NOT_FOUND = "Room not found";

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TransactionTemplate transactionTemplate;

    /**
     * Creates the service with its dependencies.
     *
     * @param bookingRepository     the bookings, to lock the room's booking
     * @param bookingItemRepository the booked rooms
     * @param transactionManager    runs each registration in one transaction, ended inside this class
     */
    public RegistrationService(BookingRepository bookingRepository, BookingItemRepository bookingItemRepository,
                               PlatformTransactionManager transactionManager){
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * Checks the guest in to a room.
     *
     * @param itemId the id of the room
     * @throws NotFoundException if there is no room with this id
     * @throws ConflictException if the room or its booking is cancelled, it is already checked in, it is
     *                           too early or too late to check in, or the booking is being changed right now
     */
    public void checkIn(UUID itemId){
        registerUnderBookingLock(itemId, (booking, item) -> {
            LocalDateTime now = LocalDateTime.now();
            RegistrationRules.checkCanCheckIn(booking, item, now);
            item.checkIn();
        });
    }

    /**
     * Checks the guest out of a room, at any time after check-in.
     *
     * @param itemId the id of the room
     * @throws NotFoundException if there is no room with this id
     * @throws ConflictException if the room is not checked in, it is already checked out, or the booking is
     *                           being changed right now
     */
    public void checkOut(UUID itemId){
        registerUnderBookingLock(itemId, (booking, item) -> {
            RegistrationRules.checkCanCheckOut(item);
            item.checkOut();
        });
    }

    /**
     * Finds the room, locks its booking without waiting, reads the room again
     * under the lock, and registers the change in one transaction. The change
     * is saved when the transaction commits.
     *
     * @param itemId       the id of the room
     * @param registration checks the rules and changes the room, given the locked booking and the room read
     *                     under the lock. Throws to refuse, which rolls everything back
     * @throws NotFoundException if there is no room with this id
     * @throws ConflictException if the change is refused, or the booking is being changed right now
     */
    private void registerUnderBookingLock(UUID itemId, BiConsumer<Booking, BookingItem> registration){
        // Outside the transaction: only to know which booking to lock
        UUID bookingId = bookingItemRepository.findByItemId(itemId)
                .orElseThrow(() -> new NotFoundException(ROOM_NOT_FOUND))
                .getBooking().getBookingId();

        try {
            transactionTemplate.executeWithoutResult(status -> {
                Booking booking = bookingRepository.findLockedByBookingId(bookingId)
                        .orElseThrow(() -> new NotFoundException(ROOM_NOT_FOUND));
                // Read again under the lock: the first read may be older than a change committed since.
                // Fresh only because open-in-view is off, so the first read's persistence context is already closed
                BookingItem item = bookingItemRepository.findByItemId(itemId)
                        .orElseThrow(() -> new NotFoundException(ROOM_NOT_FOUND));
                registration.accept(booking, item);
            });
        } catch (PessimisticLockingFailureException e){
            // Another request holds the lock: a check-in, check-out or cancellation of this booking right now. Refused at once
            throw new ConflictException(BookingRepository.BOOKING_BEING_CHANGED);
        }
    }
}
