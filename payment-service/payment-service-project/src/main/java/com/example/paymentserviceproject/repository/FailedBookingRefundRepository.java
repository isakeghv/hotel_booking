package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.FailedBookingRefund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Failed refunds of whole bookings. Only the inherited {@code save} is used.
 */
public interface FailedBookingRefundRepository extends JpaRepository<FailedBookingRefund, UUID> {
}
