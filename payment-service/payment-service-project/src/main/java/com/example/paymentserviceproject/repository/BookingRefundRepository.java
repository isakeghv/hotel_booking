package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.BookingRefund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Refunded bookings, by booking id. Only the inherited {@code existsById} and
 * {@code saveAndFlush} are used.
 */
public interface BookingRefundRepository extends JpaRepository<BookingRefund, UUID> {
}
