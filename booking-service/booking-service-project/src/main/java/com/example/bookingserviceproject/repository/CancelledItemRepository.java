package com.example.bookingserviceproject.repository;

import com.example.bookingserviceproject.model.CancelledItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Cancelled rooms. Only used to save: a room's cancellation is loaded with the
 * room itself ({@code BookingItem.getCancellation()}).
 */
public interface CancelledItemRepository extends JpaRepository<CancelledItem, UUID> {
}
