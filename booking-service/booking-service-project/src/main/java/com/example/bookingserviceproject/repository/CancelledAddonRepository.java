package com.example.bookingserviceproject.repository;

import com.example.bookingserviceproject.model.CancelledAddon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Cancelled extras. Only used to save: an extra's cancellation is loaded with the
 * extra itself ({@code BookingAddon.getCancellation()}).
 */
public interface CancelledAddonRepository extends JpaRepository<CancelledAddon, UUID> {
}
