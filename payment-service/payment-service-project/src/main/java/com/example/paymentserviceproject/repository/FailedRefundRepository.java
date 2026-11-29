package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.FailedRefund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Refund events that failed their last retry. Only the inherited {@code save} is used.
 */
public interface FailedRefundRepository extends JpaRepository<FailedRefund, UUID> {
}
